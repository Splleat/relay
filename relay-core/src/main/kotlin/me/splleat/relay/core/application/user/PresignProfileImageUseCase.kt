package me.splleat.relay.core.application.user

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.support.PresignResult
import me.splleat.relay.core.application.user.dto.PresignProfileImageCommand
import me.splleat.relay.core.common.BusinessException
import me.splleat.relay.core.common.file.FileErrorCode
import me.splleat.relay.core.infrastructure.storage.S3StorageService

@UseCase
class PresignProfileImageUseCase(
    private val storageService: S3StorageService
) {

    fun execute(command: PresignProfileImageCommand): PresignResult {

        if (!command.contentType.startsWith("image/")) {
            throw BusinessException(FileErrorCode.UNSUPPORTED_TYPE)
        }

        if (command.size !in 0..1_000_000) {
            throw BusinessException(FileErrorCode.TOO_LARGE_SIZE)
        }

        val presign = storageService.presign("profiles/${command.userId}", command.name, command.contentType, command.size)

        return PresignResult.from(presign)
    }
}
