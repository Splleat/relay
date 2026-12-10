package me.splleat.relay.core.application.support

import me.splleat.relay.core.domain.user.User
import me.splleat.relay.core.domain.user.UserService
import me.splleat.relay.core.infrastructure.storage.S3StorageService
import org.springframework.stereotype.Component

@Component
class UserProfileReader(
    private val userService: UserService,
    private val storageService: S3StorageService,
) {

    fun getProfile(userId: Long): UserProfile {
        return toProfile(userService.getUser(userId))
    }

    fun getProfiles(userIds: List<Long>): List<UserProfile> {
        return userService.getUsers(userIds).map(::toProfile)
    }

    private fun toProfile(user: User): UserProfile {
        val imageUrl = user.imageUrl?.let { storageService.keyToPublicUrl(it) }

        return UserProfile.from(user, imageUrl)
    }
}
