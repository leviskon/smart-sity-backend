package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.domain.dashboard.entities.SmartDashboard
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import java.util.UUID

@Service
class GetDashboardByIdUsecase(
    private val dashboardRepository: DashboardRepository,
    private val translationService: TranslationService,
) {
    private val logger = LogManager.getLogger(this::class.java)

    fun execute(dashboardUUID: UUID) : SmartDashboard {
        logger.info("GetDashboardByIdUsecase start executing for dashboardUUID: $dashboardUUID")
        val dashboard = dashboardRepository
            .findByDashboardUUIDAndDashboardDeletedFalse(dashboardUUID)
            .orElseThrow { SmartNotFoundException(
                translationService.translate("validation.dashboard.not.found.by.uuid", dashboardUUID))}
        logger.info("GetDashboardByIdUsecase successfully executed for dashboardUUID: $dashboardUUID")
        return dashboard
    }
}