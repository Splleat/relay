package me.splleat.relay.core.application.channel.dto

import me.splleat.relay.core.domain.channel.DirectChannel
import me.splleat.relay.core.domain.user.User

data class DirectChannelListResult(
    val directChannelResults: List<DirectChannelResult>
) {
    companion object {
        fun from(users: List<User>, dmMap: Map<Long, DirectChannel>) =
            DirectChannelListResult(users.map { DirectChannelResult.from(it, dmMap.getValue(it.requireId())) })
    }
}
