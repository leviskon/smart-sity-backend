package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.DashboardPlaylistRepository
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.entities.request.dashboard.ActiveDashboardPlaylistApiRequest
import ru.smart.executor.usecases.access.CheckDashboardAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID

@Service
class ActiveDashboardPlaylistUsecase(
    private val dashboardRepository: DashboardRepository,
    private val dashboardPlaylistRepository: DashboardPlaylistRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkDashboardAccessUsecase: CheckDashboardAccessUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(dashboardUUID: UUID, request: ActiveDashboardPlaylistApiRequest) {
        logger.info("ActiveDashboardPlaylistUsecase executing by dashboardUUID: $dashboardUUID with request: $request")

        val user = getUserFromContextUsecase.execute()
        checkDashboardAccessUsecase.execute(dashboardUUID, user)
        dashboardRepository
            .existsByDashboardUUIDAndDashboardDeletedFalse(dashboardUUID)
            .takeIf { !it }
            ?.also { throw SmartNotFoundException(
                translationService.translate("validation.dashboard.not.found.by.uuid", dashboardUUID)
            )}

        val dashboard = dashboardPlaylistRepository
            .findByDashboardPlaylistUUIDAndDashboardPlaylistDeletedFalse(request.dashboardPlaylistUUID)
            .orElseThrow { SmartValidationException(
                translationService.translate("validation.dashboard.active.playlist"),
                listOf(ExceptionFieldValidationDetail(
                    "dashboardPlaylistUUID",
                    translationService.translate("validation.playlist.not.found.by.uuid", request.dashboardPlaylistUUID)
                ))
            )}

        dashboard.isActive = !dashboard.isActive
        dashboard.updateBy = user.userName
        dashboardPlaylistRepository.save(dashboard)
    }

//    fun deactivateDashboardPlaylist(
//        dashboardUUID: UUID,
//        dashboardPlaylistUUID: UUID,
//        userName: String) : List<SmartDashboardPlaylist> {
//
//        return dashboardPlaylistRepository
//            .findActiveByDashboardUUIDAndNotDeleted(dashboardUUID)
//            .ifPresent { dashboardPlaylistToDeactivate ->
//
//                if (dashboardPlaylistToDeactivate.dashboardPlaylistUUID == dashboardPlaylistUUID) {
//                    throw SmartValidationException(
//                        translationService.translate("validation.dashboard.active.playlist"),
//                        listOf(ExceptionFieldValidationDetail(
//                            "dashboardPlaylistUUID",
//                            translationService.translate("validation.dashboard.playlist.active.exist")
//                        ))
//                    )
//                }
//
//                dashboardPlaylistToDeactivate.isActive = false
//                dashboardPlaylistToDeactivate.updateBy = userName
//                return dashboardPlaylistToDeactivate
//            }
//    }
}