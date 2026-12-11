package me.splleat.relay.core.application.message.dto

import me.splleat.relay.core.domain.message.Attachment
import me.splleat.relay.core.domain.message.Message
import java.time.LocalDateTime

data class MessageResult(
    val messageId: Long,
    val channelId: Long,
    val senderId: Long,
    val content: String,
    val attachments: List<AttachmentResult>,
    val createdAt: LocalDateTime,
) {
    companion object {
        fun from(message: Message, attachments: List<AttachmentResult>) =
            MessageResult(
                message.requireId(),
                message.channelId,
                message.userId,
                message.content,
                attachments,
                message.requireCreatedAt()
            )
    }
}

data class AttachmentResult(
    val id: Long,
    val name: String,
    val url: String,
    val contentType: String,
    val size: Long,
) {
    companion object {
        fun from(url: String, attachment: Attachment) =
            AttachmentResult(attachment.requireId(), attachment.originalName, url, attachment.contentType, attachment.size)
    }
}
