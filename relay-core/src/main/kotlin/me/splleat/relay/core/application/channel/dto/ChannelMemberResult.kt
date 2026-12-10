package me.splleat.relay.core.application.channel.dto

import me.splleat.relay.core.application.support.UserProfile

data class ChannelMemberResult(
    val userId: Long,
    val name: String,
    val imageUrl: String?,
) {
    companion object {
        fun from(profile: UserProfile) =
            ChannelMemberResult(profile.id, profile.name, profile.imageUrl)
    }
}
