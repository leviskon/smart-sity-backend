package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.UserRepository
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID
import javax.transaction.Transactional

@Service
class DeleteDashboardsUsecase(
    private val dashboardRepository: DashboardRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val userRepository: UserRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    @Transactional
    fun execute(dashboardUUIDs: Set<UUID>) {
        logger.info("DeleteDashboardsUsecase executing by dashboardUUIDs: $dashboardUUIDs")
        val user = getUserFromContextUsecase.execute()

        val dashboards = dashboardRepository
            .findAllByDashboardUUIDInAndDashboardDeletedFalse(dashboardUUIDs)

        if (dashboards.size < dashboardUUIDs.size) {
            (dashboardUUIDs - dashboards.map{ it.dashboardUUID }.toSet())
                .also { notFoundUUDIs ->
                    if (notFoundUUDIs.isNotEmpty()) {
                        throw SmartNotFoundException(
                            translationService.translate(
                                "validation.dashboard.not.found.by.uuids", notFoundUUDIs.joinToString(", ")
                            )
                        )
                    }
                }
        }

        deleteDashboardUsers(dashboards.map { it.dashboardUserUUID }.toSet(), user.userName)

        dashboards.forEach {
            it.dashboardDeleted = true
            it.updatedBy = user.userName
        }

        dashboardRepository.saveAll(dashboards)
    }

    private fun deleteDashboardUsers(userUUIDs: Set<UUID>, updatedBy: String) {
        val dashboardUsers = userRepository.findAllByUserUUIDInAndUserDeletedFalse(userUUIDs)

        if (dashboardUsers.size < userUUIDs.size) {
            (userUUIDs - dashboardUsers.map{ it.userUUID }.toSet())
                .also { notFoundUUIDs ->
                    if (notFoundUUIDs.isNotEmpty()) {
                        logger.error("DeleteDashboardsUsecase executed with error. " +
                                "Inconsistency detected during dashboards deletion: " +
                                "some UUIDs of dashboard users were " +
                                "not found in the users table: $notFoundUUIDs")
                    }
                }
        }

        dashboardUsers.forEach {
            it.userDeleted = true
            it.updatedBy = updatedBy
        }

        userRepository.saveAll(dashboardUsers)
    }
}