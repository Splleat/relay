package me.splleat.relay.core.domain

import jakarta.persistence.MappedSuperclass
import java.time.Instant


@MappedSuperclass
abstract class SoftDeletableEntity: BaseEntity() {
    var deletedAt: Instant? = null
        protected set

    val isDeleted: Boolean get() = deletedAt != null

    protected fun markDeleted() {
        check(deletedAt == null) { "이미 삭제된 엔티티" }
        deletedAt = Instant.now()
    }
}
