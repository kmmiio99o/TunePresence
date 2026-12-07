package dev.zaveqo.tunepresence.integration.discord

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class DiscordAuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtEpochSeconds: Long
)

object DiscordAuthTokenStore {
    private const val PREFERENCES = "discord_auth"
    private const val KEY_ALIAS = "tunepresence_discord_auth"
    private const val KEY_IV = "token_iv"
    private const val KEY_CIPHERTEXT = "token_ciphertext"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val TAG_LENGTH_BITS = 128

    @Synchronized
    @Throws(GeneralSecurityException::class, IOException::class)
    fun load(context: Context): DiscordAuthTokens? {
        val preferences = preferences(context)
        val ivValue = preferences.getString(KEY_IV, null)
        val ciphertextValue = preferences.getString(KEY_CIPHERTEXT, null)
        if (ivValue == null && ciphertextValue == null) return null
        if (ivValue == null || ciphertextValue == null) {
            throw IllegalStateException("Saved Discord authorization data is incomplete")
        }

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateKey(),
            GCMParameterSpec(TAG_LENGTH_BITS, Base64.decode(ivValue, Base64.NO_WRAP))
        )
        val plaintext = cipher.doFinal(Base64.decode(ciphertextValue, Base64.NO_WRAP))
        val input = DataInputStream(ByteArrayInputStream(plaintext))
        val tokens = DiscordAuthTokens(
            accessToken = input.readUTF(),
            refreshToken = input.readUTF(),
            expiresAtEpochSeconds = input.readLong()
        )
        if (tokens.accessToken.isBlank()) {
            throw IllegalStateException("Saved Discord authorization data is invalid")
        }
        return tokens
    }

    @Synchronized
    @Throws(GeneralSecurityException::class, IOException::class)
    fun save(context: Context, accessToken: String, refreshToken: String, expiresInSeconds: Long) {
        require(accessToken.isNotBlank())
        val outputBytes = ByteArrayOutputStream()
        DataOutputStream(outputBytes).use { output ->
            output.writeUTF(accessToken)
            output.writeUTF(refreshToken)
            output.writeLong(System.currentTimeMillis() / 1000 + expiresInSeconds)
        }

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val ciphertext = cipher.doFinal(outputBytes.toByteArray())
        val committed = preferences(context).edit()
            .putString(KEY_IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString(KEY_CIPHERTEXT, Base64.encodeToString(ciphertext, Base64.NO_WRAP))
            .commit()
        if (!committed) throw IOException("Could not save Discord authorization data")
    }

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        keyGenerator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return keyGenerator.generateKey()
    }
}
