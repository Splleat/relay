package me.splleat.relay.core.application.message.dto

data class PresignAttachmentCommand(
    val userId: Long,
    val channelId: Long,
    val name: String,
    val contentType: String,
    val size: Long,
)
