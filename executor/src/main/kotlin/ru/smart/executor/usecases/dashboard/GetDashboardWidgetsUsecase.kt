package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.postgres.repository.WidgetRepository
import ru.smart.executor.entities.response.widget.WidgetApiModel
import java.util.*

@Service
class GetDashboardWidgetsUsecase(
    private val widgetRepository: WidgetRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(dashboardUUID: UUID) : List<WidgetApiModel> {
        logger.info("GetDashboardWidgetsUsecase executing with dashboardUUID: $dashboardUUID")

        return widgetRepository.findByDashboardUUID(dashboardUUID).map {
            WidgetApiModel(
                widgetUUID = it.widgetUUID,
                widgetType = it.widgetType,
                dashboardUUID = it.dashboardUUID
            )
        }
    }

}