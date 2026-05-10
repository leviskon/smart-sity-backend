package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.smart.common.api.entities.Endpoints
import ru.smart.executor.entities.response.dashboardLogger.DashboardLogReportApiModel
import ru.smart.executor.entities.request.dashboardLogger.DashboardLogReportFilter
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.services.DashboardService
import javax.validation.Valid

@RestController(Endpoints.DashboardLog.CONTROLLER_V1)
@RequestMapping(Endpoints.DashboardLog.DASHBOARD_LOG_V1)
@Tag(name = Endpoints.DashboardLog.TAG, description = Endpoints.DashboardLog.DESCRIPTION_V1)
class DashboardLogController(
    private val dashboardService: DashboardService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @GetMapping(Endpoints.DashboardLog.Get.Reports.PATH, produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(
        summary = Endpoints.DashboardLog.Get.Reports.DESCRIPTION,
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun getDashboardLoggerReports(
        @Valid @ModelAttribute filter: DashboardLogReportFilter,
        @RequestHeader header: HttpHeaders,
    ) : PageResponseApiModel<DashboardLogReportApiModel> {
        logger.info("Host ${header.host} has got GET 'Get dashboard logs report v1' with filter: $filter")
        val dashboardLogsReport = dashboardService.getDashboardLogsReport(filter)
        logger.info("Successfully get v2 dashboard logs report. Status: 200 (OK), Response Body: $dashboardLogsReport")
        return dashboardLogsReport
    }
}
