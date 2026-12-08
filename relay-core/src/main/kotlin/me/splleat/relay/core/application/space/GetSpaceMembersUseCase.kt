package me.splleat.relay.core.application.space

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.space.dto.SpaceMemberListResult
import me.splleat.relay.core.domain.space.SpaceMember
import me.splleat.relay.core.domain.space.SpaceMemberService
import me.splleat.relay.core.domain.user.UserService
import org.springframework.transaction.annotation.Transactional

@UseCase
class GetSpaceMembersUseCase(
    private val userService: UserService,
    private val spaceMemberService: SpaceMemberService,
) {

    @Transactional(readOnly = true)
    fun execute(userId: Long, spaceId: Long): SpaceMemberListResult {
        spaceMemberService.validateSpaceMember(userId, spaceId)

        val members = spaceMemberService.getAllMembers(spaceId)
        val users = userService.getUsers(members.map(SpaceMember::userId))

        return SpaceMemberListResult.from(users, members)
    }
}
