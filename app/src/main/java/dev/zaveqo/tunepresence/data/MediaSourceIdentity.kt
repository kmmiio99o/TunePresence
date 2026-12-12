package dev.zaveqo.tunepresence.data

internal object MediaSourceIdentity {
    const val PIXEL_PLAYER_OSS_PACKAGE = "com.lostf1sh.pixelplayeross"
    private const val PIXEL_PLAYER_OSS_LABEL = "PixelPlayerOSS"

    fun displayLabel(packageName: String, applicationLabel: String): String {
        return if (packageName == PIXEL_PLAYER_OSS_PACKAGE) {
            PIXEL_PLAYER_OSS_LABEL
        } else {
            applicationLabel
        }
    }
}
