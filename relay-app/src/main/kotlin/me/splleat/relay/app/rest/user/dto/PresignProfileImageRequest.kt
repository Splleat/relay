package me.splleat.relay.app.rest.user.dto

import me.splleat.relay.core.application.user.dto.PresignProfileImageCommand

data class PresignProfileImageRequest(
    val name: String,
    val contentType: String,
    val size: Long,
) {
    fun toCommand(userId: Long) =
        PresignProfileImageCommand(userId, name, contentType, size)
}
