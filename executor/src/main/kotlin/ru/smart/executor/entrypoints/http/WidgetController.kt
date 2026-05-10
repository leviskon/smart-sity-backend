package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.smart.common.entities.DashboardWidgetType
import ru.smart.executor.entities.request.widget.CreateWidgetsForDashboardsApiRequest
import ru.smart.executor.entities.request.widget.DeleteWidgetsApiRequest
import ru.smart.common.api.entities.EnumApiModel
import ru.smart.executor.entities.response.widget.WidgetApiModel
import ru.smart.executor.services.WidgetService
import java.util.UUID

@RestController
@RequestMapping("/smart-city/api/v1/widgets")
class WidgetController(
    private val widgetService: WidgetService
) {

    private val logger = LogManager.getLogger(this::class.java)

    @PostMapping("/bulk", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Create new widgets for dashboards", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun createWidgetsForDashboards(
        @RequestBody request: CreateWidgetsForDashboardsApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : List<WidgetApiModel> {
        logger.info("Host ${header.host} has got POST 'Create widgets for dashboards' for request $request")
        val createdWidgets = widgetService.createWidgetsForDashboards(request)
        logger.info("Send response after create widgets for dashboards. List<WidgetApiModel>: $createdWidgets")
        return createdWidgets
    }

    @DeleteMapping("/bulk", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Delete widgets by widget UUIDs", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun deleteWidgets(
        @RequestBody request: DeleteWidgetsApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got DELETE 'Delete widgets' with request: $request")
        widgetService.deleteWidgets(request)
        logger.info("Send response after delete widgets. Response status: 204 (NO CONTENT)")
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/types", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Get dashboard widgets enum", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun getDashboardWidgetTypes(
        @RequestHeader header: HttpHeaders,
    ) : List<EnumApiModel<DashboardWidgetType>> {
        logger.info("Host ${header.host} has got GET 'Get dashboard widget types'")
        val dashboardWidgetTypes = widgetService.getDashboardWidgetTypes()
        logger.info("Send response after get dashboard widget types. List<EnumApiModel<DashboardWidgetType>>: $dashboardWidgetTypes")
        return dashboardWidgetTypes
    }

}