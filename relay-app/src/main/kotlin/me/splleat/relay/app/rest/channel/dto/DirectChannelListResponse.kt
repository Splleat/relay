package me.splleat.relay.app.rest.channel.dto

import me.splleat.relay.core.application.channel.dto.DirectChannelListResult

data class DirectChannelListResponse(
    val directChannels: List<DirectChannelResponse>
) {
    companion object {
        fun from(result: DirectChannelListResult) =
            DirectChannelListResponse(result.directChannelResults.map { DirectChannelResponse.from(it) })
    }
}
