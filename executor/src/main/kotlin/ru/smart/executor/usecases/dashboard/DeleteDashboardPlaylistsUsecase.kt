package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.DashboardPlaylistRepository
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.entities.request.dashboard.DeleteDashboardPlaylistApiRequest
import ru.smart.executor.usecases.access.CheckDashboardAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID
import javax.transaction.Transactional

@Service
class DeleteDashboardPlaylistsUsecase(
    private val dashboardRepository: DashboardRepository,
    private val dashboardPlaylistRepository: DashboardPlaylistRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkDashboardAccessUsecase: CheckDashboardAccessUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(dashboardUUID: UUID, request: DeleteDashboardPlaylistApiRequest) {
        logger.info("DeleteDashboardPlaylistsUsecase executing by dashboardUUID: $dashboardUUID for request: $request")
        val user = getUserFromContextUsecase.execute()
        checkDashboardAccessUsecase.execute(dashboardUUID, user)
        dashboardRepository.existsByDashboardUUIDAndDashboardDeletedFalse(dashboardUUID)
            .takeIf{ !it }
            ?.also { throw SmartNotFoundException(
                translationService.translate("validation.dashboard.not.found.by.uuid", dashboardUUID)
            )}

        val dashboardPlaylists = dashboardPlaylistRepository
            .findAllByDashboardPlaylistUUIDInAndDashboardPlaylistDeletedFalse(request.dashboardPlaylistUUIDs)

        if (dashboardPlaylists.size < request.dashboardPlaylistUUIDs.size) {
            (request.dashboardPlaylistUUIDs - dashboardPlaylists.map { it.dashboardPlaylistUUID }.toSet()).also { notFoundUUIDs ->
                if (notFoundUUIDs.isNotEmpty()) {
                    throw SmartValidationException(
                        translationService.translate("validation.dashboard.delete.playlist"),
                        listOf(
                            ExceptionFieldValidationDetail(
                            "dashboardPlaylistUUIDs",
                            translationService.translate(
                                "validation.playlist.not.found.by.uuids", notFoundUUIDs.joinToString(", ")
                            )
                        ))
                    )
                }
            }
        }

        dashboardPlaylists.forEach {
            it.dashboardPlaylistDeleted = true
            it.isActive = false
            it.updateBy = user.userName
        }

        dashboardPlaylistRepository.saveAll(dashboardPlaylists)
    }

}