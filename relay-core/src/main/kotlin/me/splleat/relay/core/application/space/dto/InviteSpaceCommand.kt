package me.splleat.relay.core.application.space.dto

data class InviteSpaceCommand(
    val inviterId: Long,
    val spaceId: Long,
    val inviteeEmail: String,
)
