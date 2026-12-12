package me.splleat.relay.core.application.channel.dto

import me.splleat.relay.core.application.support.UserProfile
import me.splleat.relay.core.domain.channel.DirectChannel

data class DirectChannelListResult(
    val directChannelResults: List<DirectChannelResult>
) {
    companion object {
        fun from(profiles: List<UserProfile>, dmMap: Map<Long, DirectChannel>, unreadChannelIds: Set<Long>) =
            DirectChannelListResult(profiles.map { profile ->
                val dmChannel = dmMap.getValue(profile.id)

                DirectChannelResult.from(profile, dmMap.getValue(profile.id), unreadChannelIds.contains(dmChannel.channelId))
            })
    }
}
