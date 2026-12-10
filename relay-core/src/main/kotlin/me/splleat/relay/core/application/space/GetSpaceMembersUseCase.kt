package me.splleat.relay.core.application.space

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.space.dto.SpaceMemberListResult
import me.splleat.relay.core.application.support.UserProfileReader
import me.splleat.relay.core.domain.space.SpaceMember
import me.splleat.relay.core.domain.space.SpaceMemberService
import org.springframework.transaction.annotation.Transactional

@UseCase
class GetSpaceMembersUseCase(
    private val spaceMemberService: SpaceMemberService,
    private val userProfileReader: UserProfileReader
) {

    @Transactional(readOnly = true)
    fun execute(userId: Long, spaceId: Long): SpaceMemberListResult {
        spaceMemberService.validateSpaceMember(userId, spaceId)

        val members = spaceMemberService.getAllMembers(spaceId)
        val profiles = userProfileReader.getProfiles(members.map(SpaceMember::userId))

        return SpaceMemberListResult.from(profiles, members)
    }
}
