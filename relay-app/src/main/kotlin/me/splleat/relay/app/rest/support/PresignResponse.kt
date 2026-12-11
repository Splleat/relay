package me.splleat.relay.app.rest.support

import me.splleat.relay.core.application.support.PresignResult

data class PresignResponse(
    val key: String,
    val url: String,
) {
    companion object {
        fun from(result: PresignResult) =
            PresignResponse(result.key, result.url)
    }
}
