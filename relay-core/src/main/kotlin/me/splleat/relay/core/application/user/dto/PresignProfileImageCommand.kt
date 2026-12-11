package me.splleat.relay.core.application.user.dto

data class PresignProfileImageCommand(
    val userId: Long,
    val name: String,
    val contentType: String,
    val size: Long,
)
