package ru.smart.executor.dataproviders.postgres.entities

import org.springframework.data.domain.Persistable
import ru.smart.common.domain.dataproviders.postgres.entities.AbstractEntity
import java.time.LocalTime
import java.util.UUID
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.Id
import javax.persistence.Table
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_schedule_modes")
data class SmartScheduleMode(
    @Id
    @Column(name = "schedule_mode_uuid", unique = true)
    @NotNull
    val modeUUID: UUID = UUID.randomUUID(),

    @Column(name = "dashboard_schedule_uuid", nullable = false)
    val scheduleUUID: UUID,

    @Column(name = "schedule_mode_value", nullable = false)
    var modeValue: Int,

    @Column(name = "start_time", nullable = false)
    var startTime: LocalTime,

    @Column(name = "end_time", nullable = false)
    var endTime: LocalTime,

    @Column(name = "created_by", updatable = false)
    val createdBy: String,

    @Column(name = "updated_by", updatable = false)
    var updatedBy: String
) : AbstractEntity(), Persistable<UUID> {
    @Transient
    private var _isNew: Boolean = false
    override fun getId(): UUID = modeUUID
    override fun isNew(): Boolean = _isNew
    fun markNew(): SmartScheduleMode = apply { _isNew = true }
}