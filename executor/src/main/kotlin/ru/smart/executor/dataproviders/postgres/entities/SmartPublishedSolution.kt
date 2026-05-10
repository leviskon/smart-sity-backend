package ru.smart.executor.dataproviders.postgres.entities

import com.fasterxml.jackson.databind.JsonNode
import org.hibernate.annotations.Type
import org.springframework.data.domain.Persistable
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.util.UUID
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Id
import javax.persistence.Table
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_solutions")
data class SmartPublishedSolution(
    @Id
    @Column(name = "solution_uuid", unique = true)
    @NotNull
    val solutionUUID: UUID = UUID.randomUUID(),

    @Column(name = "solution_code", nullable = false)
    var solutionCode: String,

    @Column(name = "solution_name", nullable = false)
    var solutionName: String,

    @Column(name = "solution_width", nullable = false)
    var solutionWidth: Int,

    @Column(name = "solution_height", nullable = false)
    var solutionHeight: Int,

    @Type(type = "jsonb")
    @Column(name = "solution_payload", columnDefinition = "jsonb", nullable = true)
    var solutionPayload: JsonNode? = null,

    @Column(name = "solution_deleted", nullable = false)
    var solutionDeleted: Boolean = false,

    @Column(name = "created_by", updatable = false)
    val createdBy: String,

    @Column(name = "updated_by")
    var updatedBy: String
): AbstractEntity(), Persistable<UUID> {
    @Transient
    private var _isNew: Boolean = false
    override fun getId(): UUID = solutionUUID
    override fun isNew(): Boolean = _isNew
    fun markNew(): SmartPublishedSolution = apply { _isNew = true }
}