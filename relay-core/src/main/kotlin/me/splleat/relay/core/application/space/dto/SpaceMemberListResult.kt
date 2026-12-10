package me.splleat.relay.core.application.space.dto

import me.splleat.relay.core.application.support.UserProfile
import me.splleat.relay.core.domain.space.SpaceMember

data class SpaceMemberListResult(
    val members: List<SpaceMemberResult>
) {
    companion object {
        fun from (profiles: List<UserProfile>, spaceMembers: List<SpaceMember>): SpaceMemberListResult {
            val userMap = profiles.associateBy { it.id }

            val results: List<SpaceMemberResult> = spaceMembers.map { member ->
                val profile = userMap.getValue(member.userId)

                SpaceMemberResult.from(profile, member)
            }

            return SpaceMemberListResult(results)
        }
    }
}
