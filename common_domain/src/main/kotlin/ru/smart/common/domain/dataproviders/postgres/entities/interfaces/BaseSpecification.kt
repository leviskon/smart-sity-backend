package ru.smart.common.domain.dataproviders.postgres.entities.interfaces

import org.springframework.data.jpa.domain.Specification
import ru.smart.common.domain.dataproviders.postgres.entities.AggregateRoot
import java.io.Serializable

interface BaseSpecification<TEntity: AggregateRoot<ID>, ID: Serializable> {

    fun isNotDeleted(): Specification<TEntity> {
        return Specification { root, _, criteriaBuilder ->
            criteriaBuilder.equal(root.get<Boolean>("deleted"), false)
        }
    }

    fun <ID : Serializable> isEqualToId(id: ID): Specification<TEntity> {
        return Specification { root, _, criteriaBuilder ->
            criteriaBuilder.equal(root.get<ID>("id"), id)
        }
    }
}