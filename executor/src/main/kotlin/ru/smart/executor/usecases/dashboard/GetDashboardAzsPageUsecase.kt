package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.domain.dashboard.projections.DashboardPageProjection
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.entities.request.dashboard.DashboardPageApiRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.dashboard.DashboardPageApiModel
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toDashboardPageItemApiModel
import ru.smart.common.api.utils.toEndTimestamp
import ru.smart.common.api.utils.toLocalDate
import ru.smart.common.api.utils.toStartTimestamp
import ru.smart.executor.util.page.getPageRequest
import ru.smart.executor.util.page.getPageResponseApiModel
import ru.smart.executor.validators.date.DatesValidator
import java.time.LocalDate
import java.util.*
import javax.transaction.Transactional

@Service
class GetDashboardAzsPageUsecase(
    private val dashboardRepository: DashboardRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val datesValidator: DatesValidator,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: DashboardPageApiRequest) : PageResponseApiModel<DashboardPageApiModel> {
        logger.info("GetDashboardAzsPageUsecase executing for request: $request")
        val allowedFields = getAllowedSortableDashboardPageFields()
        val pageable = request.getPageRequest(allowedFields, "dashboardUUID")
        val user = getUserFromContextUsecase.execute()

        val azsTypes = if (request.dashboardType == null) {
            DashboardTypeEnum
                .getScreensaverVideoDashboardTypes()
        } else {
            DashboardTypeEnum
                .getScreensaverVideoDashboardTypes()
                .filterTo(mutableSetOf()) { it == request.dashboardType }
        }

        val dashboardPageProjection = when (user.groupName) {
            UserGroupEnum.ADMIN -> {
                logger.info("Returning dashboard AZS page for ADMIN with UUID: ${user.userUUID}")
                getAdminPlaylistAzsPage(azsTypes, request, pageable)
            }
            UserGroupEnum.CLIENT -> {
                logger.info("Returning dashboard AZS page for USER with userUUID: ${user.userUUID}, clientUUID: ${user.clientUUID}")
                getUserPlaylistAzsPage(azsTypes, user.clientUUID, request, pageable)
            }
            else -> {
                logger.info("Returning empty dashboard AZS page for unknown user group: ${user.groupName}")
                PageImpl(emptyList(), pageable, 0)
            }
        }

        val dashboardPageItemApiModels = dashboardPageProjection.content.map { it.toDashboardPageItemApiModel() }
        return dashboardPageProjection.getPageResponseApiModel(dashboardPageItemApiModels)
    }

    fun getAdminPlaylistAzsPage(
        azsTypes: Set<DashboardTypeEnum>,
        request: DashboardPageApiRequest,
        pageable: PageRequest,
    ) : Page<DashboardPageProjection> {

        val dates = getLocalDates(request)

        return dashboardRepository.findDashboardAzsPage(
            azsTypes = azsTypes,
            clientUUID = null,
            search = request.search?.lowercase(),
            status = request.dashboardIsOnline,
            startDate = dates.component1()?.toStartTimestamp(),
            endDate = dates.component2()?.toEndTimestamp(),
            pageable = pageable
        )
    }

    fun getUserPlaylistAzsPage(
        azsTypes: Set<DashboardTypeEnum>,
        clientUUID: UUID?,
        request: DashboardPageApiRequest,
        pageable: PageRequest,
    ) : Page<DashboardPageProjection> {

        return if (clientUUID != null) {
            val dates = getLocalDates(request)

            dashboardRepository.findDashboardAzsPage(
                azsTypes = azsTypes,
                clientUUID = clientUUID,
                search = request.search?.lowercase(),
                status = request.dashboardIsOnline,
                startDate = dates.component1()?.toStartTimestamp(),
                endDate = dates.component2()?.toEndTimestamp(),
                pageable = pageable
            )
        } else {
            PageImpl(emptyList(), pageable, 0)
        }
    }

    private fun getLocalDates(request: DashboardPageApiRequest) : Pair<LocalDate?, LocalDate?> {
        val startDate = request.startDate?.toLocalDate()
        val endDate = request.endDate?.toLocalDate()

        datesValidator.validateEndDateMoreWhenStartDate(
            startDateTime = startDate,
            endDateTime = endDate,
            "endDate"
        )

        return startDate to endDate
    }

    private fun getAllowedSortableDashboardPageFields() : Set<String> {
        return setOf(
            "dashboardUUID",
            "dashboardName",
            "dashboardPayload",
            "dashboardIsOnline",
            "dashboardCode",
            "created",
            "updated",
        )
    }
}