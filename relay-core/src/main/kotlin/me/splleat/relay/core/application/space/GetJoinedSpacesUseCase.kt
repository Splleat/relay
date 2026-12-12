package me.splleat.relay.core.application.space

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.space.dto.JoinedSpacesResult
import me.splleat.relay.core.application.space.dto.SpaceSummaryResult
import me.splleat.relay.core.domain.channel.ChannelMemberService
import me.splleat.relay.core.domain.space.SpaceMemberService
import me.splleat.relay.core.domain.space.SpaceService
import org.springframework.transaction.annotation.Transactional

@UseCase
class GetJoinedSpacesUseCase(
    private val spaceService: SpaceService,
    private val spaceMemberService: SpaceMemberService,
    private val channelMemberService: ChannelMemberService,
) {

    @Transactional(readOnly = true)
    fun execute(userId: Long): JoinedSpacesResult {
        val spaceIds = spaceMemberService.getAllSpaceIdByUser(userId)
        val spaces = spaceService.getSpaces(spaceIds)
        val unreadSpaceIds = channelMemberService.getUnreadSpaceIds(userId).toSet()

        return JoinedSpacesResult.from(spaces, unreadSpaceIds)
    }
}
