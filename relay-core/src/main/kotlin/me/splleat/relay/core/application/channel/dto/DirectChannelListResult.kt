package me.splleat.relay.core.application.channel.dto

import me.splleat.relay.core.application.support.UserProfile
import me.splleat.relay.core.domain.channel.DirectChannel

data class DirectChannelListResult(
    val directChannelResults: List<DirectChannelResult>
) {
    companion object {
        fun from(profiles: List<UserProfile>, dmMap: Map<Long, DirectChannel>) =
            DirectChannelListResult(profiles.map { DirectChannelResult.from(it, dmMap.getValue(it.id)) })
    }
}
