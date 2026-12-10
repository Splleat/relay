package me.splleat.relay.core.application.space.dto

import me.splleat.relay.core.application.support.UserProfile
import me.splleat.relay.core.domain.space.SpaceMember
import me.splleat.relay.core.domain.space.SpaceRole

data class SpaceMemberResult(
    val userId: Long,
    val name: String,
    val imageUrl: String?,
    val spaceRole: SpaceRole,
) {
    companion object {
        fun from(
            profile: UserProfile,
            spaceMember: SpaceMember,
        ) =
            SpaceMemberResult(spaceMember.userId, profile.name, profile.imageUrl, spaceMember.spaceRole)
    }
}
