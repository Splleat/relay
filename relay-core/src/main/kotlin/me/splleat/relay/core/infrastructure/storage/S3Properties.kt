package me.splleat.relay.core.infrastructure.storage

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("storage")
data class S3Properties(
    val endpoint: String,
    val bucket: String,
    val publicUrl: String,
    val accessKey: String,
    val secretKey: String,
)
