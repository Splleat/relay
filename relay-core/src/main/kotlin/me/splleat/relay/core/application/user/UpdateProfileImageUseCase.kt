package me.splleat.relay.core.application.user

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.user.dto.UpdateProfileImageCommand
import me.splleat.relay.core.common.BusinessException
import me.splleat.relay.core.common.file.FileErrorCode
import me.splleat.relay.core.domain.user.ProfileImagePolicy
import me.splleat.relay.core.domain.user.UserService
import me.splleat.relay.core.infrastructure.storage.S3StorageService

@UseCase
class UpdateProfileImageUseCase(
    private val userService: UserService,
    private val storageService: S3StorageService,
) {

    fun execute(command: UpdateProfileImageCommand) {
        if (!command.key.startsWith(ProfileImagePolicy.prefix(command.userId))) {
            throw BusinessException(FileErrorCode.MISMATCH_KEY)
        }

        val metadata = storageService.getMetadata(command.key)

        if (metadata.size > ProfileImagePolicy.MAX_SIZE) {
            throw BusinessException(FileErrorCode.INVALID_SIZE)
        }

        if (!ProfileImagePolicy.isAllowedType(metadata.contentType)) {
            throw BusinessException(FileErrorCode.UNSUPPORTED_TYPE)
        }

        userService.updateProfileImage(command.userId, command.key)
    }
}
