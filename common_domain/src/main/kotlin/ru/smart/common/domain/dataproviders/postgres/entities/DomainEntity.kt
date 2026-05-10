package ru.smart.common.domain.dataproviders.postgres.entities

import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import org.springframework.data.domain.Persistable
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.io.Serializable
import java.sql.Timestamp
import javax.persistence.*

@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
abstract class DomainEntity<ID : Serializable>(
    id: ID,
) : Persistable<ID> {

    @field:Id
    @field:Column(name = "id", nullable = false, updatable = false, unique = true)
    @JvmField
    protected var id: ID? = id

    @field:Transient
    private var isNew = false

    @field:CreationTimestamp
    @field:Column(nullable = false, updatable = false)
    open var created: Timestamp? = null
        protected set

    @field:UpdateTimestamp
    @field:Column(nullable = false)
    open var updated: Timestamp? = null
        protected set

    override fun getId(): ID = id ?: throw IllegalStateException("ID is not initialized")
    override fun isNew(): Boolean = isNew

    fun markNew() {
        isNew = true
    }

    @PostLoad
    @PostPersist
    @PostUpdate
    fun markNotNew() {
        this.isNew = false
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as DomainEntity<*>

        return id != null && id == other.id
    }

    override fun hashCode(): Int = id?.hashCode() ?: 0

    override fun toString(): String {
        return "${this::class.simpleName}(id=$id, createdAt=$created, updatedAt=$updated)"
    }
}

