package me.splleat.relay.core.application.channel.dto

import me.splleat.relay.core.domain.channel.DirectChannel
import me.splleat.relay.core.domain.user.User

data class DirectChannelResult(
    val userId: Long,
    val channelId: Long,
    val name: String,
    val imageUrl: String?,
) {
    companion object {
        fun from(user: User, dm: DirectChannel) =
            DirectChannelResult(user.requireId(), dm.channelId, user.name, user.imageUrl)
    }
}
