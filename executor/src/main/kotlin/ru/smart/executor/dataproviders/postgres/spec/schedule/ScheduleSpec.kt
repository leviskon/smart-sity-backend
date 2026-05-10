package ru.smart.executor.dataproviders.postgres.spec.schedule

import ru.smart.executor.dataproviders.postgres.entities.SmartSchedule
import ru.smart.executor.domain.common.spec.inList
import ru.smart.executor.domain.common.spec.likeIgnoreCase
import java.util.UUID

object ScheduleSpec {
    fun hasNameLike(search: String?) = likeIgnoreCase<SmartSchedule>("scheduleName", search)
    fun hasUUIDs(uuids: Collection<UUID>) = inList<SmartSchedule, UUID>("scheduleUUID", uuids)
}