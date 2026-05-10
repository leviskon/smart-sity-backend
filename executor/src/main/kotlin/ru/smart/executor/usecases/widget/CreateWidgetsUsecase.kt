package ru.smart.executor.usecases.widget

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartWidget
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.dataproviders.postgres.repository.WidgetRepository
import ru.smart.executor.entities.request.widget.CreateWidgetsForDashboardsApiRequest
import ru.smart.executor.entities.response.widget.WidgetApiModel
import ru.smart.executor.usecases.user.GetUserFromContextUsecase

@Service
class CreateWidgetsUsecase(
    private val widgetRepository: WidgetRepository,
    private val dashboardRepository: DashboardRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: CreateWidgetsForDashboardsApiRequest) : List<WidgetApiModel> {
        logger.info("CreateWidgetsForDashboardsUsecase executing for request: $request")

        val widgetGroupedByDashboardUUID = request.widgets
            .groupBy { it.dashboardUUID }
            .mapValues { entry -> entry.value.map { it.widgetType }.toSet() }

        val dashboardUUIDs = widgetGroupedByDashboardUUID.keys

        dashboardRepository
            .findAllByDashboardUUIDInAndDashboardDeletedFalse(dashboardUUIDs)
            .also { existingDashboards ->
                if (existingDashboards.size < dashboardUUIDs.size) {
                    throw SmartNotFoundException(
                        translationService.translate(
                            "validation.dashboard.not.found.by.uuids",
                            (dashboardUUIDs - existingDashboards.map { it.dashboardUUID }.toSet()).joinToString(", "))
                    )
                }
            }

        val existingWidgets = widgetRepository
            .findAllByDashboardUUIDIn(dashboardUUIDs)
            .groupBy { it.dashboardUUID }
            .mapValues { entry -> entry.value.map { it.widgetType }.toSet() }

        val user = getUserFromContextUsecase.execute()

        val widgetsToCreate = widgetGroupedByDashboardUUID.flatMap { (dashboardUUID, widgetTypes) ->
            val existingWidgetTypes = existingWidgets[dashboardUUID] ?: emptySet()

            widgetTypes
                .filter { it !in existingWidgetTypes }
                .map { SmartWidget(
                    widgetType = it,
                    dashboardUUID = dashboardUUID,
                    createdBy = user.userName
                )}
        }

        return widgetRepository.saveAll(widgetsToCreate).map {
            WidgetApiModel(
                widgetUUID = it.widgetUUID,
                dashboardUUID = it.dashboardUUID,
                widgetType = it.widgetType
            )
        }
    }

}