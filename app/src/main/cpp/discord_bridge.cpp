#define DISCORDPP_IMPLEMENTATION
#include <discordpp.h>

#include <jni.h>
#include <android/log.h>

#include <atomic>
#include <algorithm>
#include <chrono>
#include <condition_variable>
#include <ctime>
#include <deque>
#include <functional>
#include <memory>
#include <mutex>
#include <optional>
#include <string>
#include <thread>
#include <utility>

namespace {

constexpr char kLogTag[] = "TunePresenceDiscord";
constexpr char kTransparentArtworkUrl[] = "https://www.google.com/images/cleardot.gif";
JavaVM* javaVm = nullptr;
jobject bridgeObject = nullptr;
jmethodID presenceResultMethod = nullptr;
jmethodID authorizationStateMethod = nullptr;
jmethodID tokensUpdatedMethod = nullptr;
std::atomic<bool> running = false;
std::atomic<bool> reconnectRequested = false;
std::atomic<bool> authorizationRequested = false;
std::atomic<bool> clientReady = false;
std::atomic<bool> tokenApplied = false;
std::atomic<bool> connectionDesired = false;
std::atomic<bool> connectionStateChanged = false;
std::mutex queueMutex;
std::condition_variable queueCondition;
std::deque<std::function<void()>> workQueue;
std::unique_ptr<discordpp::Client> client;
uint64_t applicationId = 0;
std::string accessToken;
std::string refreshToken;
int64_t tokenExpiresAtEpochSeconds = 0;

void reportPresenceResult(bool successful, const std::string& message) {
    JNIEnv* env = nullptr;
    bool attached = false;
    if (javaVm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6) != JNI_OK) {
        if (javaVm->AttachCurrentThread(&env, nullptr) != JNI_OK) {
            __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Could not attach callback thread");
            return;
        }
        attached = true;
    }

    jstring javaMessage = env->NewStringUTF(message.c_str());
    env->CallVoidMethod(bridgeObject, presenceResultMethod, successful ? JNI_TRUE : JNI_FALSE, javaMessage);
    env->DeleteLocalRef(javaMessage);
    if (env->ExceptionCheck()) {
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Presence callback raised a Java exception");
        env->ExceptionClear();
    }
    if (attached) {
        javaVm->DetachCurrentThread();
    }
}

void reportAuthorizationState(bool authorized, bool authorizing, const std::string& message) {
    JNIEnv* env = nullptr;
    bool attached = false;
    if (javaVm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6) != JNI_OK) {
        if (javaVm->AttachCurrentThread(&env, nullptr) != JNI_OK) {
            __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Could not attach authorization callback thread");
            return;
        }
        attached = true;
    }

    jstring javaMessage = env->NewStringUTF(message.c_str());
    env->CallVoidMethod(
        bridgeObject,
        authorizationStateMethod,
        authorized ? JNI_TRUE : JNI_FALSE,
        authorizing ? JNI_TRUE : JNI_FALSE,
        javaMessage
    );
    env->DeleteLocalRef(javaMessage);
    if (env->ExceptionCheck()) {
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Authorization callback raised a Java exception");
        env->ExceptionClear();
    }
    if (attached) {
        javaVm->DetachCurrentThread();
    }
}

bool persistTokens(const std::string& access, const std::string& refresh, int32_t expiresIn) {
    JNIEnv* env = nullptr;
    bool attached = false;
    if (javaVm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6) != JNI_OK) {
        if (javaVm->AttachCurrentThread(&env, nullptr) != JNI_OK) {
            __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Could not attach token storage thread");
            return false;
        }
        attached = true;
    }

    jstring javaAccess = env->NewStringUTF(access.c_str());
    jstring javaRefresh = env->NewStringUTF(refresh.c_str());
    const jboolean saved = env->CallBooleanMethod(
        bridgeObject,
        tokensUpdatedMethod,
        javaAccess,
        javaRefresh,
        static_cast<jlong>(expiresIn)
    );
    env->DeleteLocalRef(javaAccess);
    env->DeleteLocalRef(javaRefresh);
    const bool raised = env->ExceptionCheck();
    if (raised) {
        __android_log_print(ANDROID_LOG_ERROR, kLogTag, "Secure token storage callback raised a Java exception");
        env->ExceptionClear();
    }
    if (attached) {
        javaVm->DetachCurrentThread();
    }
    return saved == JNI_TRUE && !raised;
}

void enqueue(std::function<void()> work) {
    {
        std::lock_guard<std::mutex> lock(queueMutex);
        workQueue.push_back(std::move(work));
    }
    queueCondition.notify_one();
}

std::string toUtf8(JNIEnv* env, jstring value) {
    if (value == nullptr) return {};
    const char* chars = env->GetStringUTFChars(value, nullptr);
    if (chars == nullptr) return {};
    std::string result(chars);
    env->ReleaseStringUTFChars(value, chars);
    return result;
}

void applyToken(
    const std::string& access,
    const std::string& refresh,
    int32_t expiresIn,
    discordpp::AuthorizationTokenType tokenType,
    bool saveTokens
) {
    client->UpdateToken(tokenType, access, [access, refresh, expiresIn, saveTokens](
        discordpp::ClientResult result
    ) {
        if (!result.Successful()) {
            __android_log_print(
                ANDROID_LOG_WARN,
                kLogTag,
                "Could not apply Discord authorization token: %s",
                result.Error().c_str()
            );
            reportAuthorizationState(false, false, result.Error());
            return;
        }

        accessToken = access;
        refreshToken = refresh;
        tokenApplied.store(true);
        tokenExpiresAtEpochSeconds = std::time(nullptr) + expiresIn;
        std::string message;
        if (saveTokens && !persistTokens(access, refresh, expiresIn)) {
            message = "Discord authorized, but the session could not be saved securely.";
        }
        __android_log_print(ANDROID_LOG_INFO, kLogTag, "Discord authorization token accepted");
        reportAuthorizationState(true, false, message);
        if (connectionDesired.load()) {
            connectionStateChanged.store(true);
            queueCondition.notify_one();
        }
    });
}

void refreshStoredToken() {
    if (refreshToken.empty()) {
        reportAuthorizationState(false, false, "Discord authorization expired. Please authorize again.");
        return;
    }
    client->RefreshToken(applicationId, refreshToken, [](
        discordpp::ClientResult result,
        std::string newAccessToken,
        std::string newRefreshToken,
        discordpp::AuthorizationTokenType tokenType,
        int32_t expiresIn,
        std::string
    ) {
        if (!result.Successful()) {
            __android_log_print(ANDROID_LOG_WARN, kLogTag, "Discord refresh token failed: %s", result.Error().c_str());
            reportAuthorizationState(false, false, result.Error());
            return;
        }
        __android_log_print(ANDROID_LOG_INFO, kLogTag, "Discord access token refreshed");
        applyToken(
            newAccessToken,
            newRefreshToken,
            expiresIn,
            tokenType,
            true
        );
    });
}

void beginAuthorization() {
    __android_log_print(ANDROID_LOG_INFO, kLogTag, "Starting Discord OAuth authorization");
    reportAuthorizationState(false, true, "");
    const auto codeVerifier = client->CreateAuthorizationCodeVerifier();
    if (!codeVerifier) {
        reportAuthorizationState(false, false, "Could not create secure Discord authorization data.");
        return;
    }

    discordpp::AuthorizationArgs args{};
    args.SetClientId(applicationId);
    // identify is needed to show the linked account's public profile in Settings.
    args.SetScopes(discordpp::Client::GetDefaultPresenceScopes() + " identify");
    args.SetCodeChallenge(codeVerifier.Challenge());
    client->Authorize(args, [codeVerifier](
        discordpp::ClientResult result,
        std::string code,
        std::string redirectUri
    ) {
        if (!result.Successful()) {
            __android_log_print(ANDROID_LOG_WARN, kLogTag, "Discord OAuth authorization failed: %s", result.Error().c_str());
            reportAuthorizationState(false, false, result.Error());
            return;
        }
        __android_log_print(ANDROID_LOG_INFO, kLogTag, "Discord OAuth authorization code received");
        client->GetToken(applicationId, code, codeVerifier.Verifier(), redirectUri, [](
            discordpp::ClientResult tokenResult,
            std::string newAccessToken,
            std::string newRefreshToken,
            discordpp::AuthorizationTokenType tokenType,
            int32_t expiresIn,
            std::string
        ) {
            if (!tokenResult.Successful()) {
                __android_log_print(ANDROID_LOG_WARN, kLogTag, "Discord OAuth token exchange failed: %s", tokenResult.Error().c_str());
                reportAuthorizationState(false, false, tokenResult.Error());
                return;
            }
            __android_log_print(ANDROID_LOG_INFO, kLogTag, "Discord OAuth token exchange succeeded");
            applyToken(
                newAccessToken,
                newRefreshToken,
                expiresIn,
                tokenType,
                true
            );
        });
    });
}

void runClient(
    int64_t appId,
    std::string initialAccessToken,
    std::string initialRefreshToken,
    int64_t initialExpiration
) {
    client = std::make_unique<discordpp::Client>();
    client->AddLogCallback([](
        std::string message,
        discordpp::LoggingSeverity severity
    ) {
        int priority = ANDROID_LOG_INFO;
        switch (severity) {
            case discordpp::LoggingSeverity::Verbose:
                priority = ANDROID_LOG_VERBOSE;
                break;
            case discordpp::LoggingSeverity::Info:
                priority = ANDROID_LOG_INFO;
                break;
            case discordpp::LoggingSeverity::Warning:
                priority = ANDROID_LOG_WARN;
                break;
            case discordpp::LoggingSeverity::Error:
                priority = ANDROID_LOG_ERROR;
                break;
            case discordpp::LoggingSeverity::None:
                return;
        }
        __android_log_write(priority, kLogTag, message.c_str());
    }, discordpp::LoggingSeverity::Verbose);
    applicationId = static_cast<uint64_t>(appId);
    accessToken = std::move(initialAccessToken);
    refreshToken = std::move(initialRefreshToken);
    tokenExpiresAtEpochSeconds = initialExpiration;
    client->SetApplicationId(applicationId);
    client->SetTokenExpirationCallback([]() {
        refreshStoredToken();
    });
    client->SetStatusChangedCallback([](
        discordpp::Client::Status status,
        discordpp::Client::Error error,
        int32_t errorDetail
    ) {
        const bool ready = status == discordpp::Client::Status::Ready;
        if (ready && !connectionDesired.load()) {
            clientReady.store(false);
            client->ClearRichPresence();
        } else {
            clientReady.store(ready);
        }
        __android_log_print(
            error == discordpp::Client::Error::None ? ANDROID_LOG_INFO : ANDROID_LOG_WARN,
            kLogTag,
            "Social SDK status=%s error=%s detail=%d",
            discordpp::Client::StatusToString(status).c_str(),
            discordpp::Client::ErrorToString(error).c_str(),
            errorDetail
        );
        if (status == discordpp::Client::Status::Ready) {
            reportAuthorizationState(true, false, "");
        }
        if (error != discordpp::Client::Error::None && connectionDesired.load()) {
            reportAuthorizationState(
                false,
                false,
                "Discord connection failed (error " + std::to_string(errorDetail) + ")"
            );
            reportPresenceResult(
                false,
                "Discord connection failed (error " + std::to_string(errorDetail) + ")"
            );
        }
    });

    if (accessToken.empty()) {
        __android_log_print(ANDROID_LOG_INFO, kLogTag, "No saved OAuth token; waiting for authorization");
        reportAuthorizationState(false, false, "");
    } else if (
        !refreshToken.empty() &&
        tokenExpiresAtEpochSeconds <= std::time(nullptr) + 86400
    ) {
        refreshStoredToken();
    } else {
        applyToken(
            accessToken,
            refreshToken,
            static_cast<int32_t>(std::max<int64_t>(
                tokenExpiresAtEpochSeconds - std::time(nullptr),
                0
            )),
            discordpp::AuthorizationTokenType::Bearer,
            false
        );
    }

    while (running.load()) {
        const bool reconnect = reconnectRequested.exchange(false);
        const bool connectionChanged = connectionStateChanged.exchange(false);
        if ((reconnect || connectionChanged) && client) {
            const bool shouldConnect = connectionDesired.load();
            if (reconnect || !shouldConnect) {
                const bool wasReady = clientReady.exchange(false);
                if (wasReady) {
                    client->ClearRichPresence();
                }
                client->Disconnect();
            }
            if (shouldConnect && connectionDesired.load() && !clientReady.load()) {
                if (tokenApplied.load()) {
                    __android_log_print(
                        ANDROID_LOG_INFO,
                        kLogTag,
                        "Connecting while listening activity is active"
                    );
                    client->Connect();
                } else if (accessToken.empty()) {
                    reportAuthorizationState(false, false, "");
                }
            }
        }
        if (authorizationRequested.exchange(false) && client) {
            connectionDesired.store(false);
            connectionStateChanged.store(false);
            clientReady.store(false);
            client->Disconnect();
            beginAuthorization();
        }
        if (clientReady.load()) {
            std::deque<std::function<void()>> pending;
            {
                std::lock_guard<std::mutex> lock(queueMutex);
                pending.swap(workQueue);
            }
            for (auto& work : pending) {
                work();
            }
        }
        discordpp::RunCallbacks();
        std::unique_lock<std::mutex> lock(queueMutex);
        queueCondition.wait_for(lock, std::chrono::milliseconds(16), []() {
            return !running.load() ||
                reconnectRequested.load() ||
                authorizationRequested.load() ||
            connectionStateChanged.load() ||
                (clientReady.load() && !workQueue.empty());
        });
    }
}

}  // namespace

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void*) {
    javaVm = vm;
    return JNI_VERSION_1_6;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_dev_zaveqo_tunepresence_integration_discord_DiscordSdkBridge_nativeInitialize(
    JNIEnv* env,
    jobject bridge,
    jlong appId,
    jstring initialAccessToken,
    jstring initialRefreshToken,
    jlong initialExpiration
) {
    if (running.load()) return JNI_TRUE;

    jclass bridgeClass = env->GetObjectClass(bridge);
    presenceResultMethod = env->GetMethodID(
        bridgeClass,
        "onNativePresenceResult",
        "(ZLjava/lang/String;)V"
    );
    authorizationStateMethod = env->GetMethodID(
        bridgeClass,
        "onNativeAuthorizationState",
        "(ZZLjava/lang/String;)V"
    );
    tokensUpdatedMethod = env->GetMethodID(
        bridgeClass,
        "onNativeTokensUpdated",
        "(Ljava/lang/String;Ljava/lang/String;J)Z"
    );
    env->DeleteLocalRef(bridgeClass);
    if (
        presenceResultMethod == nullptr ||
        authorizationStateMethod == nullptr ||
        tokensUpdatedMethod == nullptr
    ) {
        return JNI_FALSE;
    }

    bridgeObject = env->NewGlobalRef(bridge);
    running.store(true);
    const std::string access = toUtf8(env, initialAccessToken);
    const std::string refresh = toUtf8(env, initialRefreshToken);
    std::thread([appId, access, refresh, initialExpiration]() {
        try {
            runClient(appId, access, refresh, initialExpiration);
        } catch (const std::exception& exception) {
            running.store(false);
            clientReady.store(false);
            __android_log_print(ANDROID_LOG_ERROR, kLogTag, "SDK initialization failed: %s", exception.what());
            reportAuthorizationState(false, false, exception.what());
            reportPresenceResult(false, "");
        }
    }).detach();
    return JNI_TRUE;
}

extern "C" JNIEXPORT void JNICALL
Java_dev_zaveqo_tunepresence_integration_discord_DiscordSdkBridge_nativeAuthorize(
    JNIEnv*,
    jobject
) {
    if (running.load()) {
        authorizationRequested.store(true);
        queueCondition.notify_one();
    }
}

extern "C" JNIEXPORT void JNICALL
Java_dev_zaveqo_tunepresence_integration_discord_DiscordSdkBridge_nativeConnect(
    JNIEnv*,
    jobject
) {
    if (!running.load()) return;
    if (!connectionDesired.exchange(true)) {
        connectionStateChanged.store(true);
        queueCondition.notify_one();
    }
}

extern "C" JNIEXPORT void JNICALL
Java_dev_zaveqo_tunepresence_integration_discord_DiscordSdkBridge_nativeSetPresence(
    JNIEnv* env,
    jobject,
    jstring activityName,
    jstring title,
    jstring state,
    jstring artworkUrl,
    jlong startedAtEpochSeconds,
    jlong endsAtEpochSeconds
) {
    if (!running.load() || !connectionDesired.load()) return;
    const std::string appName = toUtf8(env, activityName);
    const std::string songTitle = toUtf8(env, title);
    const std::string activityState = toUtf8(env, state);
    const std::string imageUrl = toUtf8(env, artworkUrl);
    const std::string displayedImageUrl = imageUrl.empty()
        ? kTransparentArtworkUrl
        : imageUrl;
    const uint64_t startedAt = static_cast<uint64_t>(std::max<jlong>(startedAtEpochSeconds, 0));
    const uint64_t endsAt = static_cast<uint64_t>(std::max<jlong>(endsAtEpochSeconds, 0));
    const auto queuedAt = std::chrono::steady_clock::now();

    enqueue([
        appName, songTitle, activityState, imageUrl, displayedImageUrl,
        startedAt, endsAt, queuedAt
    ]() {
        if (!client || !connectionDesired.load()) {
            __android_log_print(ANDROID_LOG_WARN, kLogTag, "Presence update dropped: SDK client unavailable");
            return;
        }

        discordpp::Activity activity;
        activity.SetName(appName);
        activity.SetType(discordpp::ActivityTypes::Listening);
        activity.SetDetails(songTitle);
        if (!activityState.empty()) {
            activity.SetState(activityState);
        }
        activity.SetStatusDisplayType(discordpp::StatusDisplayTypes::Details);
        discordpp::ActivityAssets assets;
        assets.SetLargeImage(std::optional<std::string>{displayedImageUrl});
        activity.SetAssets(std::optional<discordpp::ActivityAssets>{std::move(assets)});
        if (startedAt > 0 && endsAt > startedAt) {
            discordpp::ActivityTimestamps timestamps;
            timestamps.SetStart(startedAt);
            timestamps.SetEnd(endsAt);
            activity.SetTimestamps(timestamps);
        }
        const bool hasArtwork = !imageUrl.empty();
        const auto submittedAt = std::chrono::steady_clock::now();
        const auto queueWaitMs = std::chrono::duration_cast<std::chrono::milliseconds>(
            submittedAt - queuedAt
        ).count();
        __android_log_print(
            ANDROID_LOG_INFO,
            kLogTag,
            "Submitting presence after queue wait=%lldms artwork=%d",
            static_cast<long long>(queueWaitMs),
            hasArtwork
        );
        client->UpdateRichPresence(std::move(activity), [hasArtwork, submittedAt](
            discordpp::ClientResult result
        ) {
            const auto callbackAt = std::chrono::steady_clock::now();
            const auto callbackWaitMs = std::chrono::duration_cast<std::chrono::milliseconds>(
                callbackAt - submittedAt
            ).count();
            __android_log_print(
                result.Successful() ? ANDROID_LOG_INFO : ANDROID_LOG_WARN,
                kLogTag,
                "Rich Presence ack after=%lldms successful=%d artwork=%d",
                static_cast<long long>(callbackWaitMs),
                result.Successful(),
                hasArtwork
            );
            reportPresenceResult(
                result.Successful(),
                result.Successful() ? "" : result.Error()
            );
        });
    });
}

extern "C" JNIEXPORT void JNICALL
Java_dev_zaveqo_tunepresence_integration_discord_DiscordSdkBridge_nativeClearPresence(
    JNIEnv*,
    jobject
) {
    const bool wasDesired = connectionDesired.exchange(false);
    if (wasDesired) {
        connectionStateChanged.store(true);
    }
    {
        std::lock_guard<std::mutex> lock(queueMutex);
        workQueue.clear();
    }
    if (wasDesired) {
        __android_log_print(ANDROID_LOG_INFO, kLogTag, "Listening activity stopped; disconnect requested");
        queueCondition.notify_one();
    }
}

extern "C" JNIEXPORT void JNICALL
Java_dev_zaveqo_tunepresence_integration_discord_DiscordSdkBridge_nativeReconnect(
    JNIEnv*,
    jobject
) {
    if (running.load() && connectionDesired.load()) {
        reconnectRequested.store(true);
        queueCondition.notify_one();
    }
}
