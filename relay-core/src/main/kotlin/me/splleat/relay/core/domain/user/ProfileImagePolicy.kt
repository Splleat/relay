package me.splleat.relay.core.domain.user

object ProfileImagePolicy {
    const val MAX_SIZE = 1_000_000L // 1MB
    fun prefix(userId: Long) = "profiles/$userId/"
    fun isAllowedType(contentType: String) = contentType.startsWith("image/")
}
