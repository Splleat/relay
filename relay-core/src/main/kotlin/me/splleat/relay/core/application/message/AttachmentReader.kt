package me.splleat.relay.core.application.message

import me.splleat.relay.core.application.message.dto.AttachmentResult
import me.splleat.relay.core.domain.message.Attachment
import me.splleat.relay.core.domain.message.AttachmentService
import me.splleat.relay.core.infrastructure.storage.S3StorageService
import org.springframework.stereotype.Component

@Component
class AttachmentReader(
    private val attachmentService: AttachmentService,
    private val storageService: S3StorageService,
) {
    fun getAttachments(messageId: Long): List<AttachmentResult> {
        return attachmentService.getAttachmentsByMessage(messageId).map(::toResult)
    }

    fun convertAttachments(attachments: List<Attachment>): List<AttachmentResult> {
        return attachments.map(::toResult)
    }

    fun getAllAttachmentsByMessages(messageIds: List<Long>) =
        attachmentService.getAttachmentsByMessages(messageIds).groupBy({ it.messageId }, ::toResult)

    private fun toResult(attachment: Attachment): AttachmentResult {
        val attachmentUrl = storageService.presignDownload(attachment.fileKey, attachment.originalName)

        return AttachmentResult.from(attachmentUrl, attachment)
    }
}
