package me.splleat.relay.app.rest.user.dto

import me.splleat.relay.core.application.user.dto.UpdateProfileImageCommand

data class UpdateProfileImageRequest(
    val key: String,
) {
    fun toCommand(userId: Long) =
        UpdateProfileImageCommand(userId, key)
}
