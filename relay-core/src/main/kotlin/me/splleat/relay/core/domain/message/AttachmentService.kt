package me.splleat.relay.core.domain.message

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AttachmentService(
    private val repository: AttachmentRepository
) {

    @Transactional
    fun registerAll(attachments: List<Attachment>): List<Attachment> {
        return repository.saveAll(attachments)
    }

    @Transactional(readOnly = true)
    fun getAttachmentsByMessage(messageId: Long): List<Attachment> {
        return repository.findAllByMessageId(messageId)
    }

    @Transactional(readOnly = true)
    fun getAttachmentsByMessages(messageIds: List<Long>) =
        repository.findAllByMessageIdIn(messageIds)
}
