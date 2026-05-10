package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.entities.PageMapper
import ru.smart.executor.entities.PageableBuilder
import ru.smart.executor.dataproviders.postgres.repository.DashboardLogRepository
import ru.smart.executor.domain.dashboardLog.projections.DashboardLogReportProjection
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.entities.request.dashboardLogger.DashboardLogReportFilter
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.dashboardLogger.DashboardLogReportApiModel
import ru.smart.executor.util.convert.v2.toApiModel
import ru.smart.common.api.utils.toLocalDateOrNull

@Service
class GetDashboardLogsReportUsecase(
    private val dashboardLogRepository: DashboardLogRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(
        filter: DashboardLogReportFilter,
    ) : PageResponseApiModel<DashboardLogReportApiModel> {
        logger.info("GetDashboardLoggerReportsUsecase executing with filter: $filter")

         return PageableBuilder(DashboardLogReportProjection::class)
            .setPageRequest(filter)
            .build()
            .let { pageable ->
                dashboardLogRepository.findDashboardLogReport(
                    filter.dashboardUUID,
                    filter.contentUUID,
                    filter.logActionStartDate?.toLocalDateOrNull(ApiModelConstants.DATE_ISO_FORMAT),
                    filter.logActionEndDate?.toLocalDateOrNull(ApiModelConstants.DATE_ISO_FORMAT),
                    pageable
                ).let { page -> PageMapper.map(page) { it.toApiModel() } }
            }
    }
}