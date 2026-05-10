package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import ru.smart.executor.dataproviders.postgres.entities.SmartScheduleMode
import java.time.LocalTime
import java.util.UUID

interface ScheduleModeRepository : JpaRepository<SmartScheduleMode, UUID>, JpaSpecificationExecutor<SmartScheduleMode> {
    @Modifying
    @Query("""
        DELETE FROM SmartScheduleMode m
        WHERE m.scheduleUUID in :scheduleUUIDs
    """)
    fun deleteByScheduleUUIDs(scheduleUUIDs: Collection<UUID>): Int

    @Modifying
    @Query("""
        DELETE FROM SmartScheduleMode m
        WHERE m.scheduleUUID = :scheduleUUID 
          AND m.modeUUID IN :modeUUIDs
    """)
    fun deleteScheduleModes(scheduleUUID: UUID, modeUUIDs: Set<UUID>)

    @Deprecated("Not needed anymore")
    @Query(value = """
        SELECT *
        FROM smart_schedule_modes m
        WHERE m.dashboard_schedule_uuid = :scheduleUUID
          AND :currentTime BETWEEN m.start_time AND m.end_time
        ORDER BY m.start_time ASC
        LIMIT 1
    """, nativeQuery = true)
    fun findFirstForTime(scheduleUUID: UUID, currentTime: LocalTime): SmartScheduleMode?

    fun findAllByScheduleUUID(scheduleUUID: UUID): List<SmartScheduleMode>
}