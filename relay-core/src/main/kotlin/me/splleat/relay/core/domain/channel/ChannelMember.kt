package me.splleat.relay.core.domain.channel

import jakarta.persistence.Entity
import jakarta.persistence.Table
import me.splleat.relay.core.domain.BaseEntity

@Entity
@Table(name = "channel_members")
open class ChannelMember private constructor(
    userId: Long,
    channelId: Long
) : BaseEntity() {
    var userId: Long = userId
        protected set

    var channelId: Long = channelId
        protected set

    var lastReadMessageId: Long? = null
        protected set

    companion object {
        fun create(userId: Long, channelId: Long) =
            ChannelMember(userId, channelId)
    }

    fun updateLastReadMessage(messageId: Long): Boolean {
        val current = lastReadMessageId
        if (current != null && current >= messageId) {
            return false
        }

        lastReadMessageId = messageId

        return true
    }
}
