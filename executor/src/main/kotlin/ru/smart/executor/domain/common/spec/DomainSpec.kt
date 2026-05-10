package ru.smart.executor.domain.common.spec

import org.springframework.data.jpa.domain.Specification
import ru.smart.common.domain.dataproviders.postgres.entities.DomainEntity
import java.io.Serializable
import java.sql.Timestamp

object DomainSpec {
    fun <T : DomainEntity<ID>, ID : Serializable> hasId(
        id: ID?
    ): Specification<T>? = equalIfNotNull("id", id)

    fun <T : DomainEntity<ID>, ID : Serializable> createdAfter(
        date: Timestamp?
    ) : Specification<T>? = between("created", date, null)

    fun <T : DomainEntity<ID>, ID : Serializable> createdBefore(
        date: Timestamp?
    ) : Specification<T>? = between("created", null, date)

    fun <T : DomainEntity<ID>, ID : Serializable> updatedAfter(
        date: Timestamp?
    ) : Specification<T>? = between("updated", date, null)

    fun <T : DomainEntity<ID>, ID : Serializable> updatedBefore(
        date: Timestamp?
    ) : Specification<T>? = between("updated", null, date)

    fun <T : DomainEntity<ID>, ID : Serializable> createdBetween(
        from: Timestamp?,
        to: Timestamp?
    ) : Specification<T>? = between("created", from, to)

    fun <T : DomainEntity<ID>, ID : Serializable> updatedBetween(
        from: Timestamp?,
        to: Timestamp?
    ) : Specification<T>? = between("updated", from, to)
}