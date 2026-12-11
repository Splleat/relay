package me.splleat.relay.app.rest.message.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import me.splleat.relay.core.application.message.dto.PresignAttachmentCommand

data class PresignAttachmentRequest(

    @field:NotBlank
    @field:Size(max = 255)
    val name: String,

    @field:NotBlank
    @field:Size(max = 100)
    val contentType: String,

    @field:Positive
    val size: Long,
) {
    fun toCommand(userId: Long, channelId: Long) =
        PresignAttachmentCommand(userId, channelId, name, contentType, size)
}
