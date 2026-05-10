package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.entities.DashboardWidgetType
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.entities.request.dashboard.DashboardsWithoutWidgetPageApiRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.dashboard.DashboardApiModel
import ru.smart.executor.util.page.getPageRequest
import ru.smart.executor.util.page.getPageResponseApiModel

@Service
class GetDashboardsWithoutWidgetPageUsecase(
    private val dashboardRepository: DashboardRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(
        widgetType: DashboardWidgetType,
        request: DashboardsWithoutWidgetPageApiRequest
    ) : PageResponseApiModel<DashboardApiModel> {
        logger.info("GetDashboardsWithoutWidgetPageUsecase executing for request: $request with widget type: $widgetType")
        val pageable = request.getPageRequest(getAllowedSortablePageFields(), "dashboardUUID")
        val pageContentProjection = dashboardRepository
            .findActiveDashboardsWithoutWidgetPage(widgetType, request.search, pageable)

        val pageItems = pageContentProjection.content.map {DashboardApiModel(
            dashboardUUID = it.dashboardUUID,
            userUUID = it.userUUID,
            dashboardCode = it.dashboardCode,
            dashboardName = it.dashboardName,
            dashboardPayload = it.dashboardPayload,
            dashboardType = it.dashboardType
        )}

        return pageContentProjection.getPageResponseApiModel(pageItems)
    }

    private fun getAllowedSortablePageFields() : Set<String> {
        return setOf(
            "dashboardUUID",
            "dashboardName",
            "dashboardType",
            "dashboardCode"
        )
    }

}