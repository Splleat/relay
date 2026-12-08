package me.splleat.relay.app.rest.space.dto

import me.splleat.relay.core.application.space.dto.SpaceMemberListResult


data class SpaceMemberListResponse(
    val members: List<SpaceMemberResponse>
) {
    companion object {
        fun from(result: SpaceMemberListResult) =
            SpaceMemberListResponse(result.members.map(SpaceMemberResponse::from))
    }
}
