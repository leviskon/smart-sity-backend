package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.executor.entities.PageMapper
import ru.smart.executor.dataproviders.postgres.repository.DashboardLogRepository
import ru.smart.executor.entities.criteria.GetDashboardLogPageRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.dashboard.DashboardLogApiModel
import ru.smart.executor.util.convert.v2.toApiModel
import ru.smart.common.api.utils.toEndTimestamp
import ru.smart.common.api.utils.toLocalDate
import ru.smart.common.api.utils.toStartTimestamp
import ru.smart.executor.util.page.getPageRequest
import ru.smart.executor.validators.date.DatesValidator
import java.time.LocalDate

@Service
class GetDashboardLogsUsecase(
    private val dashboardLogRepository: DashboardLogRepository,
    private val datesValidator: DatesValidator,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(
        dashboardUUID: String,
        request: GetDashboardLogPageRequest,
    ) : PageResponseApiModel<DashboardLogApiModel> {

        logger.info("GetDashboardLogsUsecase executing for dashboardUUID: $dashboardUUID and page request: $request")

        val startDate = request.startDate?.toLocalDate() ?: LocalDate.now().minusDays(1)
        val endDate = request.endDate?.toLocalDate() ?: LocalDate.now().plusDays(1)

        datesValidator.validateEndDateMoreWhenStartDate(
            startDate,
            endDate,
            "endDate")

        val allowedFields = getAllowedSortablePageFields()
        return request
            .getPageRequest(allowedFields)
            .let { pageable ->
                dashboardLogRepository.findDashboardLogPage(
                    dashboardUUID = dashboardUUID.toUUID(),
                    startDate = startDate.toStartTimestamp(),
                    endDate = endDate.toEndTimestamp(),
                    eventType = request.logType,
                    payload = request.search?.lowercase(),
                    pageable
                ).let { page -> PageMapper.map(page) { it.toApiModel() }}
            }
    }

    fun getAllowedSortablePageFields() : Set<String>{
        return setOf(
            "logEventType",
            "logPayload",
            "logCreated",
            "logContentShowDate",
        )
    }
}