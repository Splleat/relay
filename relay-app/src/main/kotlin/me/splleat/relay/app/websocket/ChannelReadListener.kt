package me.splleat.relay.app.websocket

import me.splleat.relay.core.application.channel.dto.ChannelReadEvent
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

@Component
class ChannelReadListener(
    private val messagingTemplate: SimpMessagingTemplate
) {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun publish(event: ChannelReadEvent) {
        messagingTemplate.convertAndSendToUser(
            event.userId.toString(),
            "/queue/events",
            ChannelReadUserEvent(event.channelId)
        )
    }
}
