package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.entities.DashboardWidgetType
import ru.smart.executor.entities.request.dashboard.DashboardsWithoutWidgetPageApiRequest
import ru.smart.executor.entities.request.widget.CreateWidgetsForDashboardsApiRequest
import ru.smart.executor.entities.request.widget.DeleteWidgetsApiRequest
import ru.smart.common.api.entities.EnumApiModel
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.dashboard.DashboardApiModel
import ru.smart.executor.entities.response.widget.WidgetApiModel
import ru.smart.executor.usecases.dashboard.GetDashboardsWithoutWidgetPageUsecase
import ru.smart.executor.usecases.widget.*

@Service
class WidgetService(
    private val deleteWidgetsUsecase: DeleteWidgetsUsecase,
    private val getWidgetTypesUsecase: GetWidgetTypesUsecase,
    private val createWidgetsUsecase: CreateWidgetsUsecase,
    private val getDashboardsWithoutWidgetPageUsecase: GetDashboardsWithoutWidgetPageUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun createWidgetsForDashboards(request: CreateWidgetsForDashboardsApiRequest)  : List<WidgetApiModel> {
        logger.info("WidgetService.createWidgetsForDashboards method executing CreateWidgetsForDashboards for request: $request")
        return createWidgetsUsecase.execute(request)
    }

    fun deleteWidgets(request: DeleteWidgetsApiRequest) {
        logger.info("WidgetService.deleteWidgets executing DeleteWidgetsUsecase with request: $request")
        deleteWidgetsUsecase.execute(request)
    }

    fun getDashboardWidgetTypes() : List<EnumApiModel<DashboardWidgetType>> {
        logger.info("WidgetService.getDashboardWidgets executing GetDashboardWidgetTypesUsecase")
        return getWidgetTypesUsecase.execute()
    }

    fun getDashboardsWithoutWidgetPage(
        widgetType: DashboardWidgetType,
        pageRequest: DashboardsWithoutWidgetPageApiRequest
    ) : PageResponseApiModel<DashboardApiModel> {
        logger.info("DashboardService.getDashboardsWithoutWidgetPage executing GetDashboardsWithoutWidgetPageUsecase request: $pageRequest")
        return getDashboardsWithoutWidgetPageUsecase.execute(widgetType, pageRequest)
    }

}

