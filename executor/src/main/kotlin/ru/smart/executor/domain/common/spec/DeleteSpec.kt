package ru.smart.executor.domain.common.spec

import org.springframework.data.jpa.domain.Specification
import ru.smart.common.domain.dataproviders.postgres.entities.interfaces.SoftDeleteEntity

object DeleteSpec {
    private const val DELETE_PROP = "deleted"

    fun <T> notDeleted(): Specification<T> where T : SoftDeleteEntity =
        Specification { root, _, cb -> cb.isFalse(root.get(DELETE_PROP)) }

    fun <T> delete() : Specification<T> where T : SoftDeleteEntity =
        Specification { root, _, cb -> cb.isTrue(root.get(DELETE_PROP)) }
}