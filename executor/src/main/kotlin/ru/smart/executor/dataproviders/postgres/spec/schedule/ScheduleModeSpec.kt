package ru.smart.executor.dataproviders.postgres.spec.schedule

import ru.smart.executor.dataproviders.postgres.entities.SmartScheduleMode
import ru.smart.executor.domain.common.spec.equalIfNotNull
import java.util.UUID

object ScheduleModeSpec {
    fun hasScheduleUUID(scheduleUUID: UUID?) = equalIfNotNull<SmartScheduleMode, UUID>("scheduleUUID", scheduleUUID)
}