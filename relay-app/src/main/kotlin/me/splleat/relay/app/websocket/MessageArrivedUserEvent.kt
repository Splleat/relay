package me.splleat.relay.app.websocket

data class MessageArrivedUserEvent(
    val spaceId: Long?,
    val channelId: Long,
) : NotificationEvent {
    override val type: String
        get() = "MESSAGE_ARRIVED"
}
