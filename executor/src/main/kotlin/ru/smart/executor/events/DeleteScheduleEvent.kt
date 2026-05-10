package ru.smart.executor.events

import org.springframework.context.ApplicationEvent
import java.util.UUID

class DeleteScheduleEvent(
    source: Any,
    val scheduleUUIDs: Set<UUID>,
)  : ApplicationEvent(source)