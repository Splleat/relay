package me.splleat.relay.core.application.user

import me.splleat.relay.core.application.UseCase
import me.splleat.relay.core.application.support.UserProfileReader
import me.splleat.relay.core.application.user.dto.UserResult
import org.springframework.transaction.annotation.Transactional

@UseCase
class GetMyProfileUseCase(
    private val userProfileReader: UserProfileReader
) {

    @Transactional(readOnly = true)
    fun execute(userId: Long): UserResult {
        val profile = userProfileReader.getProfile(userId)

        return UserResult.from(profile)
    }
}
