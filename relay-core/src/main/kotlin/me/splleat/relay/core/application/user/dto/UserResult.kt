package me.splleat.relay.core.application.user.dto

import me.splleat.relay.core.application.support.UserProfile

data class UserResult(
    val id: Long,
    val name: String,
    val email: String,
    val imageUrl: String?,
    val statusMessage: String?,
) {
    companion object {
        fun from(profile: UserProfile) =
            UserResult(profile.id, profile.name, profile.email, profile.imageUrl, profile.statusMessage)
    }
}
