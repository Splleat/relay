package me.splleat.relay.core.application.message.dto

import me.splleat.relay.core.domain.message.MessageSlice

data class ChannelMessagesResult(
    val messages: List<MessageResult>,
    val hasPrev: Boolean,
    val hasNext: Boolean,
) {
    companion object {
        fun of(slice: MessageSlice, cursor: MessageCursor, attachments: Map<Long, List<AttachmentResult>>): ChannelMessagesResult {
            val messages = slice.messages.map { MessageResult.from(it, attachments[it.requireId()].orEmpty()) }

            return when (cursor) {
                MessageCursor.Newest -> ChannelMessagesResult(messages, hasPrev = slice.hasMore, hasNext = false)
                is MessageCursor.After -> ChannelMessagesResult(messages, hasPrev = true, hasNext = slice.hasMore)
                is MessageCursor.Before -> ChannelMessagesResult(messages, hasPrev = slice.hasMore, hasNext = true)
            }
        }
    }
}
