package me.splleat.relay.core.application.message.dto

import me.splleat.relay.core.domain.message.Message
import java.util.*

data class SendMessageCommand(
    val userId: Long,
    val channelId: Long,
    val content: String,
    val idempotencyKey: UUID,
    val attachments: List<SendAttachmentCommand>
) {
    fun toEntity(): Message {
        return Message.create(userId, channelId, content, idempotencyKey)
    }
}

data class SendAttachmentCommand(
    val name: String,
    val fileKey: String,
    val size: Long,
)
