package me.splleat.relay.core.application.message

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.message.dto.PresignAttachmentCommand
import me.splleat.relay.core.application.support.PresignResult
import me.splleat.relay.core.common.BusinessException
import me.splleat.relay.core.common.file.FileErrorCode
import me.splleat.relay.core.domain.channel.ChannelMemberService
import me.splleat.relay.core.domain.message.AttachmentPolicy
import me.splleat.relay.core.infrastructure.storage.S3StorageService

@UseCase
class PresignAttachmentUseCase(
    private val channelMemberService: ChannelMemberService,
    private val storageService: S3StorageService,
) {

    fun execute(command: PresignAttachmentCommand): PresignResult {
        channelMemberService.validateChannelMember(command.userId, command.channelId)

        if (command.size !in 0..AttachmentPolicy.MAX_SIZE) {
            throw BusinessException(FileErrorCode.INVALID_SIZE)
        }

        val presign =
            storageService.presign(AttachmentPolicy.prefix(command.channelId, command.userId), command.name, command.contentType, command.size)

        return PresignResult.from(presign)
    }
}
