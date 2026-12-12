package me.splleat.relay.core.application.channel

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.channel.dto.UpdateLastReadMessageCommand
import me.splleat.relay.core.domain.channel.ChannelMemberService
import me.splleat.relay.core.domain.message.MessageService
import org.springframework.transaction.annotation.Transactional

@UseCase
class UpdateLastReadMessageUseCase(
    private val channelMemberService: ChannelMemberService,
    private val messageService: MessageService
) {

    @Transactional
    fun execute(command: UpdateLastReadMessageCommand) {
        val member = channelMemberService.getChannelMember(command.userId, command.channelId)

        messageService.validateChannelMessage(command.channelId, command.messageId)

        member.updateLastReadMessage(command.messageId)
    }
}
