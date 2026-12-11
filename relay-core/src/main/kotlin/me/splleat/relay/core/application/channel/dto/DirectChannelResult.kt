package me.splleat.relay.core.application.channel.dto

import me.splleat.relay.core.application.support.UserProfile
import me.splleat.relay.core.domain.channel.DirectChannel

data class DirectChannelResult(
    val userId: Long,
    val channelId: Long,
    val name: String,
    val imageUrl: String?,
) {
    companion object {
        fun from(profile: UserProfile, dm: DirectChannel) =
            DirectChannelResult(profile.id, dm.channelId, profile.name, profile.imageUrl)
    }
}
