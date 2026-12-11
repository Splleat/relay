package me.splleat.relay.core.application.channel

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.channel.dto.OpenDirectChannelCommand
import me.splleat.relay.core.domain.channel.ChannelMember
import me.splleat.relay.core.domain.channel.ChannelMemberService
import me.splleat.relay.core.domain.channel.ChannelService
import me.splleat.relay.core.domain.space.SpaceMemberService
import org.springframework.transaction.annotation.Transactional

@UseCase
class OpenDirectChannelUseCase(
    private val spaceMemberService: SpaceMemberService,
    private val channelService: ChannelService,
    private val channelMemberService: ChannelMemberService,
) {

    @Transactional
    fun execute(command: OpenDirectChannelCommand): Long {
        val (userId, targetId) = command.userId to command.targetId

        val channel = channelService.findDirect(userId, targetId)
            ?: run {
                if (userId != targetId) {
                    spaceMemberService.validateSharedSpace(userId, targetId)
                }

                val directChannel = channelService.registerDirect(userId, targetId)

                channelMemberService.register(ChannelMember.create(userId, directChannel.channelId))

                if (userId != targetId) {
                    channelMemberService.register(ChannelMember.create(targetId, directChannel.channelId))
                }

                directChannel
            }

        return channel.channelId
    }
}
