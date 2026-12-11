package me.splleat.relay.core.domain.message

import org.springframework.data.jpa.repository.JpaRepository

interface AttachmentRepository : JpaRepository<Attachment, Long> {
    fun findAllByMessageId(messageId: Long): List<Attachment>
    fun findAllByMessageIdIn(messageIds: List<Long>): List<Attachment>
}
