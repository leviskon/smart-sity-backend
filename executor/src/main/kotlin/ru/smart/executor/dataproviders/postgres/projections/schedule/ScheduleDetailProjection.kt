package ru.smart.executor.dataproviders.postgres.projections.schedule

import java.sql.Timestamp
import java.time.LocalTime
import java.util.UUID

interface ScheduleDetailProjection {
    val scheduleUUID: UUID
    val scheduleName: String
    val scheduleCreated: Timestamp
    val scheduleUpdated: Timestamp

    val modeUUID: UUID?
    val modeValue: Int?
    val startTime: LocalTime?
    val endTime: LocalTime?
    val modeCreated: Timestamp?
    val modeUpdated: Timestamp?
}