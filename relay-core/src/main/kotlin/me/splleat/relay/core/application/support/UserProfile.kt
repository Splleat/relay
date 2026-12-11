package me.splleat.relay.core.application.support

import me.splleat.relay.core.domain.user.User

data class UserProfile(
    val id: Long,
    val name: String,
    val email: String,
    val imageUrl: String?,
    val statusMessage: String?,
) {
    companion object {
        fun from(user: User, publicImageUrl: String?) =
            UserProfile(user.requireId(), user.name, user.email, publicImageUrl, user.statusMessage)
    }
}
