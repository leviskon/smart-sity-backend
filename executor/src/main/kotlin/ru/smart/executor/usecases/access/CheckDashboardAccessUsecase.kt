package ru.smart.executor.usecases.access

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartForbiddenException
import ru.smart.common.TranslationService
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartUser
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import java.util.*

@Service
class CheckDashboardAccessUsecase(
    private val dashboardRepository: DashboardRepository,
    private val translationService: TranslationService
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(dashboardUUID: UUID, user: SmartUser) {
        logger.info("Checking dashboard access for user: $user and dashboard UUID: $dashboardUUID")
        val isUserDashboard = dashboardRepository.isUserDashboard(dashboardUUID, user.clientUUID)

        if (!isUserDashboard && user.groupName != UserGroupEnum.ADMIN) {
            throw SmartForbiddenException(
                translationService.translate("error.auth.forbidden.dashboard.access")
            )
        }
    }
}