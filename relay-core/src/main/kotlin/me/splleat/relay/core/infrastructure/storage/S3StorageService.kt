package me.splleat.relay.core.infrastructure.storage

import me.splleat.relay.core.common.BusinessException
import me.splleat.relay.core.common.file.FileErrorCode
import org.springframework.stereotype.Service
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.HeadObjectRequest
import software.amazon.awssdk.services.s3.model.HeadObjectResponse
import software.amazon.awssdk.services.s3.model.NoSuchKeyException
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.Duration
import java.util.UUID

@Service
class S3StorageService(
    private val s3Presigner: S3Presigner,
    private val s3Client: S3Client,
    private val properties: S3Properties
) {

    fun presign(prefix: String, name: String, contentType: String, size: Long): Presign {
        val objectKey = "$prefix/${UUID.randomUUID()}${extractExtension(name)}"

        val request = PutObjectRequest.builder()
            .key(objectKey)
            .bucket(properties.bucket)
            .contentType(contentType)
            .contentLength(size)
            .build()

        val presigned = s3Presigner.presignPutObject(
            PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(5))
                .putObjectRequest(request)
                .build()
        )

        return Presign(objectKey, presigned.url().toString())
    }

    fun presignDownload(key: String, fileName: String): String {
        val request = GetObjectRequest.builder()
            .bucket(properties.bucket)
            .key(key)
            .responseContentDisposition(contentDisposition(fileName))
            .build()

        val presigned = s3Presigner.presignGetObject(
            GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofHours(24))
                .getObjectRequest(request)
                .build()
        )

        return presigned.url().toString()
    }

    fun getMetadata(key: String): FileMetadata {
        try {
            val request = HeadObjectRequest.builder()
                .bucket(properties.bucket)
                .key(key)
                .build()

            val file = s3Client.headObject(request)

            return FileMetadata.from(key, file)
        } catch (_: NoSuchKeyException) {
            throw BusinessException(FileErrorCode.NOT_FOUND)
        }
    }

    fun keyToPublicUrl(key: String): String {
        return "${properties.publicUrl.trimEnd('/')}/$key"
    }

    private fun extractExtension(name: String) =
        if (name.contains(".")) name.substring(name.lastIndexOf(".")) else ""

    private fun contentDisposition(fileName: String): String {
        val encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20")

        return "inline; filename*=UTF-8''$encoded"
    }
}

data class Presign(
    val key: String,
    val url: String
)

data class FileMetadata(
    val key: String,
    val contentType: String,
    val size: Long,
) {
    companion object {
        fun from(key: String, file: HeadObjectResponse) =
            FileMetadata(key, file.contentType(), file.contentLength())
    }
}

