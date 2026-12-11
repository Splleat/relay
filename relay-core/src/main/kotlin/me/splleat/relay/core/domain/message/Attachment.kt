package me.splleat.relay.core.domain.message

import jakarta.persistence.Entity
import jakarta.persistence.Table
import me.splleat.relay.core.domain.BaseEntity

@Entity
@Table(name = "attachments")
open class Attachment private constructor(
    messageId: Long,
    originalName: String,
    fileKey: String,
    contentType: String,
    size: Long
) : BaseEntity() {

    var messageId: Long = messageId
        protected set

    var originalName: String = originalName
        protected set

    var fileKey: String = fileKey
        protected set

    var contentType: String = contentType
        protected set

    var size: Long = size
        protected set

    companion object {
        fun create(messageId: Long, originalName: String, fileKey: String, contentType: String, size: Long) =
            Attachment(messageId, originalName, fileKey, contentType, size)
    }
}
