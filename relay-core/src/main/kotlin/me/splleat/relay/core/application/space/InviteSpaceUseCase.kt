package me.splleat.relay.core.application.space

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.space.dto.InviteSpaceCommand
import me.splleat.relay.core.domain.channel.ChannelMember
import me.splleat.relay.core.domain.channel.ChannelMemberService
import me.splleat.relay.core.domain.channel.ChannelService
import me.splleat.relay.core.domain.space.SpaceMember
import me.splleat.relay.core.domain.space.SpaceMemberService
import me.splleat.relay.core.domain.space.SpaceService
import me.splleat.relay.core.domain.user.UserService
import org.springframework.transaction.annotation.Transactional

@UseCase
class InviteSpaceUseCase(
    private val userService: UserService,
    private val spaceService: SpaceService,
    private val spaceMemberService: SpaceMemberService,
    private val channelService: ChannelService,
    private val channelMemberService: ChannelMemberService,
) {

    @Transactional
    fun execute(command: InviteSpaceCommand) {
        val inviter = spaceMemberService.getSpaceMember(command.inviterId, command.spaceId)
        val space = spaceService.getSpace(command.spaceId)

        inviter.validateOwner()
        space.validateShared()

        val invitee = userService.getUserByEmail(command.inviteeEmail)
        val inviteeSpaceMember = SpaceMember.createMember(invitee.requireId(), space.requireId())

        spaceMemberService.register(inviteeSpaceMember)

        val spaceChannels = channelService.getSpaceChannels(command.spaceId)
        val inviteeChannelMembers = spaceChannels.map { sc -> ChannelMember.create(invitee.requireId(), sc.requireId()) }

        channelMemberService.registerMembers(inviteeChannelMembers);
    }
}
