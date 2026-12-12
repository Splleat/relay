package me.splleat.relay.core.application.channel.dto

data class UpdateLastReadMessageCommand(
    val userId: Long,
    val channelId: Long,
    val messageId: Long,
)
