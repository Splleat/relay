package me.splleat.relay.core.application.channel.dto

import me.splleat.relay.core.application.support.UserProfile
import me.splleat.relay.core.domain.channel.Channel
import me.splleat.relay.core.domain.channel.ChannelType

data class ChannelResult(
    val id: Long,
    val channelType: ChannelType,
    val name: String?,
    val channelMemberList: List<ChannelMemberResult>,
) {
    companion object {
        fun from(channel: Channel, memberProfiles: List<UserProfile>) =
            ChannelResult(
                channel.requireId(),
                channel.channelType,
                channel.name,
                memberProfiles.map(ChannelMemberResult::from))
    }
}
