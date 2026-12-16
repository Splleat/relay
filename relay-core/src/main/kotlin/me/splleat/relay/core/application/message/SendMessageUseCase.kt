package me.splleat.relay.core.application.message

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.message.dto.MessageCreatedEvent
import me.splleat.relay.core.application.message.dto.MessageResult
import me.splleat.relay.core.application.message.dto.SendMessageCommand
import me.splleat.relay.core.application.message.dto.SendMessageResult
import me.splleat.relay.core.common.BusinessException
import me.splleat.relay.core.common.file.FileErrorCode
import me.splleat.relay.core.domain.channel.ChannelMemberService
import me.splleat.relay.core.domain.message.Attachment
import me.splleat.relay.core.domain.message.AttachmentPolicy
import me.splleat.relay.core.domain.message.AttachmentService
import me.splleat.relay.core.domain.message.MessageErrorCode
import me.splleat.relay.core.domain.message.MessageService
import me.splleat.relay.core.infrastructure.storage.FileMetadata
import me.splleat.relay.core.infrastructure.storage.S3StorageService
import org.springframework.context.ApplicationEventPublisher
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.resilience.annotation.Retryable
import org.springframework.transaction.support.TransactionTemplate

@Retryable(
    includes = [DataIntegrityViolationException::class],
    maxRetries = 1,
    delay = 0
)
@UseCase
class SendMessageUseCase(
    private val channelMemberService: ChannelMemberService,
    private val messageService: MessageService,
    private val attachmentService: AttachmentService,
    private val attachmentReader: AttachmentReader,
    private val storageService: S3StorageService,
    private val transactionTemplate: TransactionTemplate,
    private val eventPublisher: ApplicationEventPublisher,
) {

    fun execute(command: SendMessageCommand): SendMessageResult {
        channelMemberService.validateChannelMember(command.userId, command.channelId)

        val existing = messageService.findMessage(command.userId, command.idempotencyKey)

        if (existing != null) {
            val attachments = attachmentReader.getAttachments(existing.requireId())

            return SendMessageResult(false, MessageResult.from(existing, attachments))
        }

        if (command.content.isBlank() && command.attachments.isEmpty()) {
            throw BusinessException(MessageErrorCode.EMPTY_MESSAGE)
        }

        if (command.attachments.size > AttachmentPolicy.MAX_COUNT) {
            throw BusinessException(MessageErrorCode.TOO_MANY_ATTACHMENTS)
        }

        val metadataCache = mutableMapOf<String, FileMetadata>()
        val expectedPrefix = AttachmentPolicy.prefix(command.channelId, command.userId)

        command.attachments.forEach {
            if (!it.fileKey.startsWith(expectedPrefix)) {
                throw BusinessException(FileErrorCode.MISMATCH_KEY)
            }

            val metadata = metadataCache.getOrPut(it.fileKey) {
                storageService.getMetadata(it.fileKey)
            }

            if (metadata.size != it.size) {
                throw BusinessException(FileErrorCode.MISMATCH_SIZE)
            }
        }

        val result = transactionTemplate.execute {
            val created = messageService.register(command.toEntity())

            val attachments = command.attachments.map {
                val metadata = metadataCache.getValue(it.fileKey)
                Attachment.create(created.requireId(), it.name, it.fileKey, metadata.contentType, metadata.size)
            }

            val savedAttachments = attachmentService.registerAll(attachments)

            MessageResult.from(created, attachmentReader.convertAttachments(savedAttachments)).also {
                eventPublisher.publishEvent(MessageCreatedEvent.from(it))
            }
        }

        return SendMessageResult(true, result)
    }
}
