package me.splleat.relay.core.infrastructure.storage

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.S3Configuration
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import java.net.URI

@Configuration(proxyBeanMethods = false)
class S3Config(
    private val properties: S3Properties
) {
    private val region: Region = Region.of("auto")
    private val endpoint: URI = URI.create(properties.endpoint)
    private val credentials = StaticCredentialsProvider.create(AwsBasicCredentials.create(properties.accessKey, properties.secretKey))
    private val serviceConfiguration: S3Configuration = S3Configuration.builder()
        .pathStyleAccessEnabled(true)
        .build()

    @Bean
    fun s3Presigner(): S3Presigner {
        return S3Presigner.builder()
            .region(region)
            .credentialsProvider(credentials)
            .endpointOverride(endpoint)
            .serviceConfiguration(serviceConfiguration)
            .build()
    }

    @Bean
    fun s3Client(): S3Client {
        return S3Client.builder()
            .region(region)
            .credentialsProvider(credentials)
            .endpointOverride(endpoint)
            .serviceConfiguration(serviceConfiguration)
            .build()
    }
}
