package me.splleat.relay.app.rest.message.dto

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import me.splleat.relay.core.application.message.dto.SendAttachmentCommand
import me.splleat.relay.core.application.message.dto.SendMessageCommand
import me.splleat.relay.core.domain.message.AttachmentPolicy
import java.util.UUID

data class SendMessageRequest(

    @field:NotNull
    @field:Size(max = 1000)
    val content: String,

    @field:NotNull
    val idempotencyKey: UUID,

    @field:Size(max = AttachmentPolicy.MAX_COUNT)
    @field:Valid
    val attachments: List<SendAttachmentRequest> = emptyList()
) {
    fun toCommand(userId: Long, channelId: Long) =
        SendMessageCommand(
            userId = userId,
            channelId = channelId,
            content = content,
            idempotencyKey = idempotencyKey,
            attachments.map { it.toCommand() }
        )
}

data class SendAttachmentRequest(
    @field:NotBlank
    @field:Size(max = 255)
    val name: String,

    @field:NotBlank
    @field:Size(max = 255)
    val fileKey: String,

    @field:Positive
    val size: Long,
) {
    fun toCommand() =
        SendAttachmentCommand(name, fileKey, size)
}
