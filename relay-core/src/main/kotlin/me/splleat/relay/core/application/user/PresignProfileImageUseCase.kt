package me.splleat.relay.core.application.user

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.support.PresignResult
import me.splleat.relay.core.application.user.dto.PresignProfileImageCommand
import me.splleat.relay.core.common.BusinessException
import me.splleat.relay.core.common.file.FileErrorCode
import me.splleat.relay.core.domain.user.ProfileImagePolicy
import me.splleat.relay.core.infrastructure.storage.S3StorageService

@UseCase
class PresignProfileImageUseCase(
    private val storageService: S3StorageService
) {

    fun execute(command: PresignProfileImageCommand): PresignResult {

        if (!ProfileImagePolicy.isAllowedType(command.contentType)) {
            throw BusinessException(FileErrorCode.UNSUPPORTED_TYPE)
        }

        if (command.size !in 0..ProfileImagePolicy.MAX_SIZE) {
            throw BusinessException(FileErrorCode.INVALID_SIZE)
        }

        val presign = storageService.presign(ProfileImagePolicy.prefix(command.userId), command.name, command.contentType, command.size)

        return PresignResult.from(presign)
    }
}
