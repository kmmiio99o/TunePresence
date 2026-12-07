package dev.zaveqo.tunepresence.integration.discord

import android.graphics.Bitmap

data class DiscordAccountProfile(
    val userId: String,
    val username: String,
    val displayName: String?,
    val avatar: Bitmap?
)
