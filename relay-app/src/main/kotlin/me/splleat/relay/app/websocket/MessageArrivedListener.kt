package me.splleat.relay.app.websocket

import me.splleat.relay.core.application.message.dto.MessageCreatedEvent
import me.splleat.relay.core.application.support.UserProfileReader
import me.splleat.relay.core.domain.channel.ChannelMemberService
import me.splleat.relay.core.domain.channel.ChannelService
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

@Component
class MessageArrivedListener(
    private val messagingTemplate: SimpMessagingTemplate,
    private val channelService: ChannelService,
    private val channelMemberService: ChannelMemberService,
    private val profileReader: UserProfileReader,
) {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun publishEvent(event: MessageCreatedEvent) {
        val channel = channelService.getChannel(event.message.channelId)
        val targetUserIds = channelMemberService.getChannelMemberUserIds(event.message.channelId)
        val senderProfile = profileReader.getProfile(event.message.senderId)

        targetUserIds
            .filter { it != event.message.senderId }
            .forEach {
                messagingTemplate.convertAndSendToUser(
                    it.toString(),
                    "/queue/events",
                    MessageArrivedUserEvent.from(channel, senderProfile, event.message))
            }
    }
}
