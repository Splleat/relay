package me.splleat.relay.core.application.user.dto

import me.splleat.relay.core.infrastructure.storage.Presign

data class PresignProfileImageResult(
    val key: String,
    val url: String,
) {
    companion object {
        fun from(presign: Presign) =
            PresignProfileImageResult(presign.key, presign.url)
    }
}
