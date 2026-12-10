package me.splleat.relay.app.rest.user.dto

import me.splleat.relay.core.application.user.dto.PresignProfileImageResult

data class PresignProfileImageResponse(
    val key: String,
    val url: String,
) {
    companion object {
        fun from(result: PresignProfileImageResult) =
            PresignProfileImageResponse(result.key, result.url)
    }
}
