package me.splleat.relay.app.rest.message.dto

import me.splleat.relay.core.application.message.dto.AttachmentResult
import me.splleat.relay.core.application.message.dto.MessageResult
import java.time.LocalDateTime

data class MessageResponse(
    val messageId: Long,
    val channelId: Long,
    val senderId: Long,
    val content: String,
    val attachments: List<AttachmentResponse>,
    val createdAt: LocalDateTime,
) {
    companion object {
        fun from(result: MessageResult) =
            MessageResponse(
                result.messageId,
                result.channelId,
                result.senderId,
                result.content,
                result.attachments.map(AttachmentResponse::from),
                result.createdAt,
            )
    }
}

data class AttachmentResponse(
    val id: Long,
    val name: String,
    val url: String,
    val contentType: String,
    val size: Long,
) {
    companion object {
        fun from(result: AttachmentResult) =
            AttachmentResponse(result.id, result.name, result.url, result.contentType, result.size)
    }
}
