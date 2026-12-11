package me.splleat.relay.core.domain.message

object AttachmentPolicy {
    const val MAX_SIZE = 10_000_000L // 10MB
    const val MAX_COUNT = 10
    fun prefix(channelId: Long, userId: Long) = "attachments/$channelId/$userId/"
}
