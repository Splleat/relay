package me.splleat.relay.app.rest.user.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import me.splleat.relay.core.application.user.dto.UpdateProfileImageCommand

data class UpdateProfileImageRequest(
    @field:NotBlank
    @field:Size(max = 255)
    val key: String,
) {
    fun toCommand(userId: Long) =
        UpdateProfileImageCommand(userId, key)
}
