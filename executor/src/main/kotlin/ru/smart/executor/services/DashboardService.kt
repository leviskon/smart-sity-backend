package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.common.entities.DashboardWidgetType
import ru.smart.executor.usecases.dashboard.DeleteDashboardsUsecase
import ru.smart.executor.entities.criteria.GetDashboardLogPageRequest
import ru.smart.executor.entities.request.dashboard.*
import ru.smart.executor.entities.request.dashboardLogger.DashboardLogReportFilter
import ru.smart.common.api.entities.ExtendedEnumApiModel
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.dashboard.*
import ru.smart.executor.entities.response.dashboardLogger.DashboardLogReportApiModel
import ru.smart.executor.entities.response.setting.SettingDetailsApiModel
import ru.smart.executor.entities.response.widget.WidgetApiModel
import ru.smart.executor.usecases.dashboard.*
import ru.smart.executor.usecases.dashboard.GetDashboardWidgetsUsecase
import ru.smart.executor.usecases.dashboard.GetDashboardGazSettingsUsecase
import ru.smart.executor.usecases.dashboard.GetDashboardPetrolStationVideoSettingsUsecase
import ru.smart.executor.entities.response.solution.DashboardSolutionApiModel
import ru.smart.executor.util.convert.toApiModel
import ru.smart.executor.util.convert.toSettingDetailsApiModel
import java.util.*

@Service
class DashboardService(
    private val createDashboardUsecase: CreateDashboardUsecase,
    private val updateDashboardUsecase: UpdateDashboardUsecase,
    private val getDashboardsUsecase: GetDashboardsUsecase,
    private val getDashboardUsecase: GetDashboardUsecase,
    private val deleteDashboardsUsecase: DeleteDashboardsUsecase,
    private val getDashboardSettingsUsecase: GetDashboardSettingsUsecase,
    private val getDashboardLogsUsecase: GetDashboardLogsUsecase,
    private val createDashboardLogUsecase: CreateDashboardLogUsecase,
    private val getDashboardPageUsecase: GetDashboardPageUsecase,
    private val getDashboardAzsPageUsecase: GetDashboardAzsPageUsecase,
    private val getDashboardSizesUsecase: GetDashboardSizesUsecase,
    private val gatDashboardCounterUsecase: GetDashboardCounterUsecase,
    private val addDashboardPlaylistsUsecase: AddDashboardPlaylistsUsecase,
    private val deleteDashboardPlaylistsUsecase: DeleteDashboardPlaylistsUsecase,
    private val getDashboardPlaylistPageUsecase: GetDashboardPlaylistPageUsecase,
    private val activeDashboardPlaylistUsecase: ActiveDashboardPlaylistUsecase,
    private val getDashboardsWithoutWidgetPageUsecase: GetDashboardsWithoutWidgetPageUsecase,
    private val getDashboardWidgetsUsecase: GetDashboardWidgetsUsecase,
    private val getDashboardGazSettingsUsecase: GetDashboardGazSettingsUsecase,
    private val getDashboardPetrolStationVideoSettingsUsecase: GetDashboardPetrolStationVideoSettingsUsecase,
    private val getDashboardSolutionUsecase: GetDashboardSolutionUsecase,
    private val getDashboardLogsReportUsecase: GetDashboardLogsReportUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun createDashboard(request: CreateDashboardApiRequest) : DashboardApiModel {
        logger.info("DashboardService execute createDashboard. request: $request")
        return createDashboardUsecase.execute(request, false).toApiModel()
    }

    fun getAllByDashboardDeletedFalse() : List<DashboardApiModel> {
        logger.info("DashboardService execute getAllByDashboardDeletedFalseUseCase.")
        return getDashboardsUsecase.execute()
    }

    fun getDashboardPageItem(dashboardUUID: String) : DashboardPageApiModel {
        logger.info("DashboardService execute getDashboardByIdAndDashboardDeletedFalseUseCase.$dashboardUUID")
        return getDashboardUsecase.execute(dashboardUUID.toUUID())
    }

    fun updateDashboard(request: UpdateDashboardApiRequest) : DashboardApiModel {
        logger.info("DashboardService execute updateDashboardByIdUseCase.")
        return updateDashboardUsecase.execute(request)
    }

    fun deletedDashboards(dashboardUUID: Set<UUID>) {
        logger.info("DashboardService execute deleteDashboardByIdUseCase.$dashboardUUID")
        deleteDashboardsUsecase.execute(dashboardUUID)
    }

    fun getDashboardSettings(dashboardUUID: UUID) : DashboardSettingsApiModel {
        logger.info("DashboardService execute getDashboardSettingsUseCase.$dashboardUUID")
        return getDashboardSettingsUsecase.execute(dashboardUUID)
    }

    fun getDashboardLogs(
        dashboardUUID: String,
        filter: GetDashboardLogPageRequest
    ) : PageResponseApiModel<DashboardLogApiModel> {
        logger.info("DashboardService execute GetDashboardLogsUsecase by dashboardUUID: $dashboardUUID")
        return getDashboardLogsUsecase.execute(dashboardUUID, filter)
    }

    fun createDashboardLog(dashboardUUID: UUID, request: CreateDashboardLogApiRequest) {
        logger.info("DashboardService execute CreateDashboardLogUsecase by dashboardUUID: $dashboardUUID for request: $request")
        createDashboardLogUsecase.execute(dashboardUUID, request)
    }

    fun getDashboardPage(
        request: DashboardPageApiRequest
    ) : PageResponseApiModel<DashboardPageApiModel> {
        logger.info("DashboardService execute GetDashboardPageUsecase for request: $request")
        return getDashboardPageUsecase.execute(request)
    }

    fun getDashboardAzsPage(
        request: DashboardPageApiRequest
    ) : PageResponseApiModel<DashboardPageApiModel> {
        logger.info("DashboardService execute GetDashboardAzsPageUsecase for request: $request")
        return getDashboardAzsPageUsecase.execute(request)
    }

    fun getDashboardSizes() : List<ExtendedEnumApiModel<DashboardTypeEnum>> {
        logger.info("DashboardService execute GetDashboardTypesUsecase")
        return getDashboardSizesUsecase.execute()
    }

    fun getDashboardCounter() : DashboardCounterApiModel {
        logger.info("DashboardService execute gatDashboardCounterUsecase")
        return gatDashboardCounterUsecase.execute()
    }

    fun addDashboardPlaylists(dashboardUUID: UUID, request: AddDashboardPlaylistsApiRequest) {
        logger.info("DashboardService execute AddDashboardPlaylistsUsecase by dashboardUUID: $dashboardUUID fro request: $request")
        addDashboardPlaylistsUsecase.execute(dashboardUUID, request)
    }

    fun activeDashboardPlaylist(dashboardUUID: UUID, request: ActiveDashboardPlaylistApiRequest) {
        logger.info("DashboardService execute ")
        activeDashboardPlaylistUsecase.execute(dashboardUUID, request)
    }

    fun deleteDashboardPlaylists(dashboardUUID: UUID, request: DeleteDashboardPlaylistApiRequest) {
        logger.info("DashboardService execute DeleteDashboardPlaylistsUsecase by dashboardUUID: $dashboardUUID for request: $request")
        deleteDashboardPlaylistsUsecase.execute(dashboardUUID, request)
    }

    fun getDashboardPlaylistPage(
        dashboardUUID: UUID,
        request: DashboardPlaylistPageApiRequest
    ) : PageResponseApiModel<DashboardPlaylistPageApiModel> {
        logger.info("DashboardService execute GetDashboardPlaylistPageUsecase by dashboardUUID: $dashboardUUID with request: $request")
        return getDashboardPlaylistPageUsecase.execute(dashboardUUID, request)
    }

    fun getDashboardsWithoutWidgetPage(
        widgetType: DashboardWidgetType,
        pageRequest: DashboardsWithoutWidgetPageApiRequest
    ) : PageResponseApiModel<DashboardApiModel> {
        logger.info("DashboardService.getDashboardsWithoutWidgetPage executing GetDashboardsWithoutWidgetPageUsecase request: $pageRequest")
        return getDashboardsWithoutWidgetPageUsecase.execute(widgetType, pageRequest)
    }

    fun getDashboardWidgets(dashboardUUID: UUID) : List<WidgetApiModel> {
        logger.info("DashboardService.getDashboardWidgets executing GetDashboardWidgetsUsecase with dashboardUUID: $dashboardUUID")
        return getDashboardWidgetsUsecase.execute(dashboardUUID)
    }

    fun getDashboardGazSettings(dashboardUUID: String) : List<SettingDetailsApiModel> {
        logger.info("DashboardService.getDashboardGazSettings executing GetSettingsUsecase by UUID: $dashboardUUID")
        return getDashboardGazSettingsUsecase.execute(dashboardUUID).map { it.toSettingDetailsApiModel() }
    }

    fun getDashboardPetrolStationVideoSettings(dashboardUUID: String) : List<SettingDetailsApiModel> {
        logger.info("DashboardService.getPetrolStationSettings executing GetDashboardPetrolStationVideoSettings by UUID: $dashboardUUID")
        return getDashboardPetrolStationVideoSettingsUsecase.execute(dashboardUUID).map { it.toSettingDetailsApiModel() }
    }

    fun getDashboardLogsReport(
        filter: DashboardLogReportFilter
    ) : PageResponseApiModel<DashboardLogReportApiModel> {
        logger.info("DashboardService.getDashboardLogsReport executing GetDashboardLogsReportUsecase with filter: $filter")
        return getDashboardLogsReportUsecase.execute(filter)
    }

    fun getDashboardSolution(dashboardUUID: UUID) : DashboardSolutionApiModel {
        logger.info("DashboardLogService.getDashboardSolution start executing GetDashboardSolutionUsecase for dashboardUUID: $dashboardUUID")
        val dashboardSolution = getDashboardSolutionUsecase.execute(dashboardUUID)
        logger.info("DashboardLogService.getDashboardSolution successfully executed GetDashboardSolutionUsecase for dashboardUUID: $dashboardUUID")
        return dashboardSolution
    }
}