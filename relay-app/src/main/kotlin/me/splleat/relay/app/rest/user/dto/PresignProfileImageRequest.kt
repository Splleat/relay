package me.splleat.relay.app.rest.user.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import me.splleat.relay.core.application.user.dto.PresignProfileImageCommand

data class PresignProfileImageRequest(
    @field:NotBlank
    @field:Size(max = 255)
    val name: String,

    @field:NotBlank
    @field:Size(max = 255)
    val contentType: String,

    @field:Positive
    val size: Long,
) {
    fun toCommand(userId: Long) =
        PresignProfileImageCommand(userId, name, contentType, size)
}
