package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import ru.smart.executor.dataproviders.postgres.entities.SmartSchedule
import ru.smart.executor.dataproviders.postgres.projections.schedule.ScheduleDetailProjection
import java.util.UUID

interface ScheduleRepository : JpaRepository<SmartSchedule, UUID>, JpaSpecificationExecutor<SmartSchedule> {
    @Query("""
        select 
            s.scheduleUUID as scheduleUUID,
            s.scheduleName as scheduleName,
            s.created as scheduleCreated,
            s.updated as scheduleUpdated,
            m.modeUUID as modeUUID,
            m.modeValue as modeValue,
            m.startTime as startTime,
            m.endTime as endTime,
            m.created as modeCreated,
            m.updated as modeUpdated
        from SmartSchedule s
        left join SmartScheduleMode m 
            on m.scheduleUUID = s.scheduleUUID
        where s.scheduleUUID = :scheduleUUID
    """)
    fun findScheduleDetails(@Param("scheduleUUID") scheduleUUID: UUID): List<ScheduleDetailProjection>
}

