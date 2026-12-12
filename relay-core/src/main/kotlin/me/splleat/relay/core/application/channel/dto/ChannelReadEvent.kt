package me.splleat.relay.core.application.channel.dto

data class ChannelReadEvent(
    val userId: Long,
    val channelId: Long,
)
