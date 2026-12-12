package me.splleat.relay.core.application.channel

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.channel.dto.ChannelReadEvent
import me.splleat.relay.core.application.channel.dto.UpdateLastReadMessageCommand
import me.splleat.relay.core.domain.channel.ChannelMemberService
import me.splleat.relay.core.domain.message.MessageService
import org.springframework.context.ApplicationEventPublisher
import org.springframework.transaction.annotation.Transactional

@UseCase
class UpdateLastReadMessageUseCase(
    private val channelMemberService: ChannelMemberService,
    private val messageService: MessageService,
    private val eventPublisher: ApplicationEventPublisher
) {

    @Transactional
    fun execute(command: UpdateLastReadMessageCommand) {
        val member = channelMemberService.getChannelMember(command.userId, command.channelId)

        messageService.validateChannelMessage(command.channelId, command.messageId)

        val changed = member.updateLastReadMessage(command.messageId)

        if (changed) {
            eventPublisher.publishEvent(ChannelReadEvent(command.userId, command.channelId))
        }
    }
}
