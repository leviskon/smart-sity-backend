package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import ru.smart.executor.services.DashboardService
import ru.smart.executor.util.validation.RequestValidator
import javax.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.common.entities.DashboardWidgetType
import ru.smart.executor.entities.criteria.GetDashboardLogPageRequest
import ru.smart.executor.entities.request.dashboard.*
import ru.smart.common.api.entities.ExtendedEnumApiModel
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.dashboard.*
import ru.smart.executor.entities.response.setting.SettingDetailsApiModel
import ru.smart.executor.entities.response.widget.WidgetApiModel
import ru.smart.executor.entities.response.solution.DashboardSolutionApiModel
import java.util.*

@RestController
@RequestMapping("/smart-city/api/v1/dashboards")
class DashboardController(
    private val dashboardService: DashboardService,
    private val validator: RequestValidator,
) {
    private val logger = LogManager.getLogger(this::class.java)

    @PostMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Create new dashboard",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun createDashboard(
        @Valid @RequestBody request: CreateDashboardApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : DashboardApiModel {
        logger.info("Host ${header.host} has got POST 'Create dashboard' request with request $request")
        validator.validate(request)
        val dashboard = dashboardService.createDashboard(request)
        logger.info("Send response after create dashboard. DashboardApiModel: $dashboard")
        return dashboard
    }

    @PutMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Update dashboard",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun updateDashboard(
        @Valid @RequestBody request: UpdateDashboardApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : DashboardApiModel {
        logger.info("Host ${header.host} has got PUT 'Update dashboard' request with request $request")
        validator.validate(request)
        val dashboard = dashboardService.updateDashboard(request)
        logger.info("Send response after update dashboard. DashboardApiModel: $dashboard")
        return dashboard
    }

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get all dashboards",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun getAllDashboardsAndDeletedFalse(
        @RequestHeader header: HttpHeaders
    ): List<DashboardApiModel> {
        logger.info("Host ${header.host} has got GET 'Get all dashboards' request")
        return dashboardService.getAllByDashboardDeletedFalse()
    }

    @GetMapping("/{dashboardUUID}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get dashboard by uuid",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getDashboardByIdAndDeletedFalse(
        @PathVariable dashboardUUID: String,
        @RequestHeader header: HttpHeaders
    ): DashboardPageApiModel {
        logger.info("Host ${header.host} has got GET 'Get dashboard by uuid: $dashboardUUID")
        val dashboard = dashboardService.getDashboardPageItem(dashboardUUID)
        logger.info("Send response after get all dashboards. DashboardApiModel: $dashboard")
        return dashboard
    }

    @DeleteMapping("/{dashboardUUIDs}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Delete dashboard by dashboard UUIDs",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun deleteDashboards(
        @PathVariable dashboardUUIDs: Set<UUID>,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got DELETE 'Delete dashboard by uuids' by dashboardUUIDs: $dashboardUUIDs")
        dashboardService.deletedDashboards(dashboardUUIDs)
        logger.info("Send response after delete dashboard. Response status: 204 (NO CONTENT)")
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/{dashboardUUID}/settings", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get dashboard settings by uuid",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getDashboardSettingsByUuid(
        @PathVariable dashboardUUID: UUID,
        @RequestHeader header: HttpHeaders,
    ) : DashboardSettingsApiModel {
        logger.info("Host ${header.host} has got GET 'Get dashboard settings by UUID: $dashboardUUID")
        val dashboard = dashboardService.getDashboardSettings(dashboardUUID)
        logger.info("Send response after get dashboard settings. DashboardSettingsApiModel: $dashboard")
        return dashboard
    }

    @GetMapping("/{dashboardUUID}/logs", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get dashboard logs by dashboard UUID",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun getDashboardLogs(
        @PathVariable dashboardUUID: String,
        @Valid request: GetDashboardLogPageRequest,
        @RequestHeader header: HttpHeaders,
    ) : PageResponseApiModel<DashboardLogApiModel> {
        logger.info("Host ${header.host} has got GET 'Get dashboard logs' request by UUID: $dashboardUUID " +
                "and request: $request")
        val dashboardLogs = dashboardService.getDashboardLogs(dashboardUUID, request)
        logger.info("Send response after get dashboard logs. DashboardLogApiModels: $dashboardLogs")
        return dashboardLogs
    }

    @PostMapping("/{dashboardUUID}/logs", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Create dashboard log",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun createDashboardLog(
        @PathVariable dashboardUUID: UUID,
        @Valid @RequestBody request: CreateDashboardLogApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got POST 'Create dashboard log' by dashboardUUID: $dashboardUUID request body: $request")
        dashboardService.createDashboardLog(dashboardUUID, request)
        logger.info("Send response after created dashboard log. HTTP STATUS: 200 (OK)")
        return ResponseEntity.ok().build()
    }

    @GetMapping("/page", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get dashboard page",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getDashboardPage(
        @Valid @ModelAttribute request: DashboardPageApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : PageResponseApiModel<DashboardPageApiModel> {
        logger.info("Host ${header.host} has got GET 'Get dashboard page' for request: $request")
        val dashboardPageResponseApiModel = dashboardService.getDashboardPage(request)
        logger.info("Send response after get dashboard page. " +
                "PageResponseApiModel<DashboardPageItemApiModel>: $dashboardPageResponseApiModel")
        return dashboardPageResponseApiModel
    }

    @GetMapping("/azs-page", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get dashboard page",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getDashboardAzsPage(
        @Valid @ModelAttribute request: DashboardPageApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : PageResponseApiModel<DashboardPageApiModel> {
        logger.info("Host ${header.host} has got GET 'Get dashboard azs page' for request: $request")
        val dashboardPageResponseApiModel = dashboardService.getDashboardAzsPage(request)
        logger.info("Send response after get dashboard azs page. " +
                "PageResponseApiModel<DashboardPageItemApiModel>: $dashboardPageResponseApiModel")
        return dashboardPageResponseApiModel
    }

    @GetMapping("/sizes", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get dashboard sizes",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getDashboardSize(
        @RequestHeader header: HttpHeaders,
    ) : List<ExtendedEnumApiModel<DashboardTypeEnum>> {
        logger.info("Host ${header.host} has got GET 'Get dashboard types enum'")
        val dashboardTypes = dashboardService.getDashboardSizes()
        logger.info("Send response after get dashboard types enum.")
        return dashboardTypes
    }

    @GetMapping("/counter", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get dashboard counter",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getDashboardCounter(
        @RequestHeader header: HttpHeaders,
    ) : DashboardCounterApiModel {
        logger.info("Host ${header.host} has got GET 'Get dashboard counter'")
        val dashboardCounter = dashboardService.getDashboardCounter()
        logger.info("Send response after get dashboard counter. DashboardCounterApiModel: $dashboardCounter")
        return  dashboardCounter
    }

    @PostMapping("/{dashboardUUID}/playlists", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Add playlists to dashboard",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('CLIENT.UPDATE')")
    fun addDashboardPlaylists(
        @PathVariable dashboardUUID: UUID,
        @RequestBody request: AddDashboardPlaylistsApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got POST 'Post dashboard playlists' by dashboardUUID: $dashboardUUID for request: $request")
        dashboardService.addDashboardPlaylists(dashboardUUID, request)
        logger.info("Send response after post playlists to dashboard. HTTP STATUS: 201 (CREATED)")
        return ResponseEntity.status(HttpStatus.CREATED).build()
    }

    @DeleteMapping("/{dashboardUUID}/playlists", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Delete playlists from dashboard",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('CLIENT.DELETE')")
    fun deleteDashboardPlaylists(
        @PathVariable dashboardUUID: UUID,
        @RequestBody request: DeleteDashboardPlaylistApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got DELETE 'Delete playlists from dashboard' by dashboardUUID: $dashboardUUID for request: $request")
        dashboardService.deleteDashboardPlaylists(dashboardUUID, request)
        logger.info("Send response after delete playlists from dashboard. HTTP STATUS: 204 (NO CONTENT)")
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/{dashboardUUID}/playlists", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get dashboard playlist page",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('CLIENT.READ')")
    fun getDashboardPlaylists(
        @PathVariable dashboardUUID: UUID,
        @Valid @ModelAttribute request: DashboardPlaylistPageApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : PageResponseApiModel<DashboardPlaylistPageApiModel> {
        logger.info("Host ${header.host} has got GET 'Get dashboard playlist page' by dashboardUUID: $dashboardUUID for request: $request")
        val dashboardPlaylistPage = dashboardService.getDashboardPlaylistPage(dashboardUUID, request)
        logger.info("Send response after get dashboard playlist page. PageResponseApiModel<DashboardPlaylistPageApiModel>: $dashboardPlaylistPage")
        return dashboardPlaylistPage
    }

    @PutMapping("/{dashboardUUID}/playlists/active", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Active dashboard playlist",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('CLIENT.UPDATE')")
    fun activeDashboardPlaylist(
        @PathVariable dashboardUUID: UUID,
        @Valid @RequestBody request: ActiveDashboardPlaylistApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got PUT 'Active dashboard playlist' by dashboardUUID: $dashboardUUID for request: $request")
        dashboardService.activeDashboardPlaylist(dashboardUUID, request)
        logger.info("Send response after active dashboard playlist. HTTP STATUS: 200 (OK)")
        return ResponseEntity.ok().build()
    }

    @GetMapping("/widgets/{widgetType}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get dashboards without the specified widget type",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('CLIENT.UPDATE')")
    fun getDashboardsWithoutWidgetPage(
        @PathVariable widgetType: DashboardWidgetType,
        @Valid @ModelAttribute request: DashboardsWithoutWidgetPageApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : PageResponseApiModel<DashboardApiModel> {
        logger.info("Host ${header.host} has got GET 'Get dashboards without the specified widget type' by widget type: $widgetType")
        val dashboardWithoutRequestWidget = dashboardService.getDashboardsWithoutWidgetPage(widgetType, request)
        logger.info("Send response after get dashboards without the specified widget type page. PageResponseApiModel<DashboardApiModel>: $dashboardWithoutRequestWidget")
        return dashboardWithoutRequestWidget
    }

    @GetMapping("/{dashboardUUID}/widgets", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get dashboard widgets by dashboard UUID",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun getDashboardWidgets(
        @PathVariable dashboardUUID:UUID,
        @RequestHeader header: HttpHeaders,
    ) : List<WidgetApiModel> {
        logger.info("Host ${header.host} has got GET 'Get dashboard widgets' by dashboardUUID: $dashboardUUID")
        val dashboardWidgets = dashboardService.getDashboardWidgets(dashboardUUID)
        logger.info("Send response after get widgets of dashboard. List<WidgetApiModel>: $dashboardWidgets")
        return dashboardWidgets
    }

    @GetMapping("/{dashboardUUID}/settings/gaz-types", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get dashboard gaz setting types by dashboardUUID",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getDashboardGazSettings(
        @PathVariable dashboardUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : List<SettingDetailsApiModel> {
        logger.info("Host ${header.host} has got GET 'Get dashboard gaz setting types' request with dashboardUUID: $dashboardUUID")
        val settings = dashboardService.getDashboardGazSettings(dashboardUUID)
        logger.info("Send response after get dashboard gaz setting types. SettingDetailsApiModel list: $settings")
        return settings
    }

    @GetMapping("/{dashboardUUID}/settings/petrol-station-video", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = "Get dashboard video setting types by dashboardUUID",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.READ')")
    fun getDashboardPetrolStationVideoSettings(
        @PathVariable dashboardUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : List<SettingDetailsApiModel> {
        logger.info("Host ${header.host} has got GET 'Get dashboard petrol station setting types' request with dashboardUUID: $dashboardUUID")
        val settings = dashboardService.getDashboardPetrolStationVideoSettings(dashboardUUID)
        logger.info("Send response after get dashboard petrol station setting types. SettingDetailsApiModel list: $settings")
        return settings
    }

    @GetMapping("/{dashboardUUID}/solutions")
    @Operation(
        summary = "Get dashboard published solution by ID",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getDashboardSolution(
        @PathVariable dashboardUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<DashboardSolutionApiModel> {
        logger.info("Host ${header.host} has got GET 'Get dashboard solution' for dashboardUUID: $dashboardUUID")
        val dashboardSolution = dashboardService.getDashboardSolution(dashboardUUID.toUUID())
        logger.info("Send response after get dashboard solution for dashboardUUID: $dashboardUUID." +
                "DashboardSolutionApiModel: $dashboardSolution")
        return ResponseEntity.ok(dashboardSolution)
    }
}
