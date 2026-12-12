package me.splleat.relay.app.websocket

data class ChannelReadUserEvent(
    val channelId: Long
) : NotificationEvent {
    override val type: String
        get() = "CHANNEL_READ"
}
