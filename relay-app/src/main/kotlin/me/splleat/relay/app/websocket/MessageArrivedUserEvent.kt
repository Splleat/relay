package me.splleat.relay.app.websocket

import me.splleat.relay.core.application.message.dto.MessageResult
import me.splleat.relay.core.application.support.UserProfile
import me.splleat.relay.core.domain.channel.Channel

data class MessageArrivedUserEvent(
    val messageId: Long,
    val spaceId: Long?,
    val channelName: String?,
    val channelId: Long,
    val senderName: String,
    val senderImageUrl: String?,
    val content: String,
) : NotificationEvent {
    override val type: String
        get() = "MESSAGE_ARRIVED"

    companion object {
        fun from(channel: Channel, senderProfile: UserProfile, result: MessageResult) =
            MessageArrivedUserEvent(
                result.messageId,
                channel.spaceId,
                channel.name,
                result.channelId,
                senderProfile.name,
                senderProfile.imageUrl,
                result.content.ifBlank { "파일을 전송했습니다" }
            )
    }
}
