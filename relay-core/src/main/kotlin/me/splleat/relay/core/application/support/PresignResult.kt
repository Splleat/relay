package me.splleat.relay.core.application.support

import me.splleat.relay.core.infrastructure.storage.Presign

data class PresignResult(
    val key: String,
    val url: String,
) {
    companion object {
        fun from(presign: Presign) =
            PresignResult(presign.key, presign.url)
    }
}
