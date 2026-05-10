package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.entities.response.dashboard.DashboardPageApiModel
import ru.smart.executor.usecases.access.CheckDashboardAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toDashboardPageItemApiModel
import java.util.UUID

@Service
class GetDashboardUsecase(
    private val dashboardRepository: DashboardRepository,
    private val translationService: TranslationService,
    private val checkDashboardAccessUsecase: CheckDashboardAccessUsecase,
    private val getUserFromContextUsecase: GetUserFromContextUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(dashboardUUID: UUID) : DashboardPageApiModel {
        logger.info("Execute GetDashboardByIdAndDashboardDeletedFalseUseCase with id: $dashboardUUID")
        val user = getUserFromContextUsecase.execute()

        val dashboard = dashboardRepository
            .findDashboard(dashboardUUID)
            .orElseThrow {
                SmartNotFoundException(
                    translationService.translate("validation.dashboard.not.found.by.uuid", dashboardUUID))
            }.toDashboardPageItemApiModel()

        checkDashboardAccessUsecase.execute(dashboardUUID, user)
        return dashboard
    }
}