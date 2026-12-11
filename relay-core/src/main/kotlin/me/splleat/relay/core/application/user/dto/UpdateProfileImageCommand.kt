package me.splleat.relay.core.application.user.dto

data class UpdateProfileImageCommand(
    val userId: Long,
    val key: String,
)
