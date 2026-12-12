package me.splleat.relay.app.websocket

sealed interface NotificationEvent {
    val type: String
}
