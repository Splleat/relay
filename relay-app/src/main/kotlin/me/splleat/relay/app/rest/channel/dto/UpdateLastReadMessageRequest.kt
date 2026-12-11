package me.splleat.relay.app.rest.channel.dto

import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import me.splleat.relay.core.application.channel.dto.UpdateLastReadMessageCommand

data class UpdateLastReadMessageRequest(
    @field:NotNull
    @field:Positive
    val messageId: Long
) {
    fun toCommand(userId: Long, channelId: Long) =
        UpdateLastReadMessageCommand(userId, channelId, messageId)
}
