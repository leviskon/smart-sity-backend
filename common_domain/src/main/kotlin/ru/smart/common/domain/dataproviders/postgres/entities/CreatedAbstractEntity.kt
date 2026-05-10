package ru.smart.common.domain.dataproviders.postgres.entities

import org.hibernate.annotations.CreationTimestamp
import java.sql.Timestamp
import javax.persistence.Column
import javax.persistence.MappedSuperclass

@MappedSuperclass
abstract class CreatedAbstractEntity {

    @Column
    @CreationTimestamp
    lateinit var created: Timestamp

    @Column
    lateinit var createdBy: String

    override fun toString(): String {
        return "CreatedAbstractEntity(created=$created, createdBy=$createdBy)"
    }
}
