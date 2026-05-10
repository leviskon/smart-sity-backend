package ru.smart.executor.dataproviders.postgres.entities

import org.springframework.data.domain.Persistable
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.util.UUID
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Id
import javax.persistence.Table
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_dashboard_schedules")
data class SmartSchedule(
    @Id
    @Column(name = "dashboard_schedule_uuid", unique = true)
    @NotNull
    val scheduleUUID: UUID = UUID.randomUUID(),

    @Column(name = "dashboard_schedule_name", nullable = false)
    var scheduleName: String,

    @Column(name = "created_by", updatable = false)
    val createdBy: String,

    @Column(name = "updated_by", updatable = false)
    var updatedBy: String
) : AbstractEntity(), Persistable<UUID> {
    @Transient
    private var _isNew: Boolean = false
    override fun getId(): UUID = scheduleUUID
    override fun isNew(): Boolean = _isNew
    fun markNew(): SmartSchedule = apply { _isNew = true }
}