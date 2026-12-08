package me.splleat.relay.app.rest.space.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import me.splleat.relay.core.application.space.dto.InviteSpaceCommand

data class InviteSpaceRequest(

    @field:NotBlank
    @field:Email
    val inviteeEmail: String,
) {
    fun toCommand(userId: Long, spaceId: Long) =
        InviteSpaceCommand(inviterId = userId, spaceId = spaceId, inviteeEmail = inviteeEmail)
}
