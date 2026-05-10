package ru.smart.common.domain.dataproviders.postgres.entities.interfaces

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.repository.NoRepositoryBean
import ru.smart.common.domain.dataproviders.postgres.entities.AggregateRoot
import java.io.Serializable
import java.util.*

@NoRepositoryBean
interface BaseRepository<TEntity : AggregateRoot<ID>, ID : Serializable>
    : JpaRepository<TEntity, ID>, JpaSpecificationExecutor<TEntity> {

    fun findByIdAndDeletedFalse(id: ID): Optional<TEntity>

    fun findByIdAndDeletedTrue(id: ID) : Optional<TEntity>

    fun findAllByDeletedFalse() : List<TEntity>

    fun findAllByIdInAndDeletedFalse(ids: Set<ID>) : List<TEntity>
}