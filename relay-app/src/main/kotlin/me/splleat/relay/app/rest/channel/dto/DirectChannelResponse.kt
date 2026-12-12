package me.splleat.relay.app.rest.channel.dto

import me.splleat.relay.core.application.channel.dto.DirectChannelResult

data class DirectChannelResponse(
    val userId: Long,
    val channelId: Long,
    val name: String,
    val imageUrl: String?,
    val hasUnread: Boolean,
) {
    companion object {
        fun from(result: DirectChannelResult) =
            DirectChannelResponse(result.userId, result.channelId, result.name, result.imageUrl, result.hasUnread)
    }
}
