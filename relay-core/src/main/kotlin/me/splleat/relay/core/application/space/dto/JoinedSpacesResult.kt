package me.splleat.relay.core.application.space.dto

import me.splleat.relay.core.domain.space.Space

data class JoinedSpacesResult(
    val spaces: List<SpaceSummaryResult>
) {
    companion object {
        fun from(spaces: List<Space>, unReadSpaceIds: Set<Long>) =
            JoinedSpacesResult(spaces.map { SpaceSummaryResult.from(it, unReadSpaceIds.contains(it.requireId())) })
    }
}
