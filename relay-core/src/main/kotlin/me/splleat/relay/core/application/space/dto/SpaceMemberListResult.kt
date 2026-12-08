package me.splleat.relay.core.application.space.dto

import me.splleat.relay.core.domain.space.SpaceMember
import me.splleat.relay.core.domain.user.User

data class SpaceMemberListResult(
    val members: List<SpaceMemberResult>
) {
    companion object {
        fun from (users: List<User>, spaceMembers: List<SpaceMember>): SpaceMemberListResult {
            val userMap = users.associateBy { it.requireId() }

            val results: List<SpaceMemberResult> = spaceMembers.map { member ->
                val user = userMap.getValue(member.userId)

                SpaceMemberResult(user.requireId(), user.name, user.imageUrl, member.spaceRole)
            }

            return SpaceMemberListResult(results)
        }
    }
}
