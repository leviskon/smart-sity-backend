package ru.smart.executor.listners

import org.springframework.context.event.EventListener
import org.springframework.stereotype.Service
import ru.smart.executor.events.DeleteScheduleEvent
import ru.smart.executor.usecases.dashboard.DeleteSchedulesFromDashboardsUsecase

@Service
class DeleteScheduleEventListener(
    private val deleteSchedulesFromDashboardsUsecase: DeleteSchedulesFromDashboardsUsecase,
) {
    @EventListener(DeleteScheduleEvent::class)
    fun execute(deleteScheduleEvent: DeleteScheduleEvent) {
        deleteSchedulesFromDashboardsUsecase.execute(deleteScheduleEvent.scheduleUUIDs)
    }
}