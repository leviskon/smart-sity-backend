package ru.smart.common.domain.dataproviders.postgres.entities

import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.sql.Timestamp
import javax.persistence.Column
import javax.persistence.MappedSuperclass

@MappedSuperclass
abstract class AbstractEntity {

    @Column(name = "created", nullable = false, updatable = false)
    @CreationTimestamp
    lateinit var created: Timestamp

    @Column(name = "updated", nullable = false)
    @UpdateTimestamp
    lateinit var updated: Timestamp

    override fun toString(): String {
        return "AbstractEntity(created=$created, updated=$updated)"
    }
}
