package me.splleat.relay.core.application.space.dto

import me.splleat.relay.core.domain.space.SpaceMember
import me.splleat.relay.core.domain.space.SpaceRole
import me.splleat.relay.core.domain.user.User

data class SpaceMemberResult(
    val userId: Long,
    val name: String,
    val imageUrl: String?,
    val spaceRole: SpaceRole,
) {
    companion object {
        fun from(
            user: User,
            spaceMember: SpaceMember,
        ) =
            SpaceMemberResult(spaceMember.userId, user.name, user.imageUrl, spaceMember.spaceRole)
    }
}
