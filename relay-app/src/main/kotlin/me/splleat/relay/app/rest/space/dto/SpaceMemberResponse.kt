package me.splleat.relay.app.rest.space.dto

import me.splleat.relay.core.application.space.dto.SpaceMemberResult
import me.splleat.relay.core.domain.space.SpaceRole

data class SpaceMemberResponse(
    val userId: Long,
    val name: String,
    val imageUrl: String?,
    val spaceRole: SpaceRole
) {
    companion object {
        fun from(result: SpaceMemberResult) =
            SpaceMemberResponse(result.userId, result.name, result.imageUrl, result.spaceRole)
    }
}
