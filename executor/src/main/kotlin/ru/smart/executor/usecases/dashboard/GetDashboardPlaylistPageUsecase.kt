package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.postgres.repository.DashboardPlaylistRepository
import ru.smart.executor.entities.request.dashboard.DashboardPlaylistPageApiRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.dashboard.DashboardPlaylistPageApiModel
import ru.smart.executor.usecases.access.CheckDashboardAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.page.getPageRequest
import ru.smart.executor.util.page.getPageResponseApiModel
import java.util.*

@Service
class GetDashboardPlaylistPageUsecase(
    private val dashboardPlaylistRepository: DashboardPlaylistRepository,
    private val checkDashboardAccessUsecase: CheckDashboardAccessUsecase,
    private val getUserFromContextUsecase: GetUserFromContextUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(
        dashboardUUID: UUID,
        request: DashboardPlaylistPageApiRequest
    ) : PageResponseApiModel<DashboardPlaylistPageApiModel> {
        logger.info("GetDashboardPlaylistPageUsecase executing by dashboardUUID: $dashboardUUID for request: $request")
        val user = getUserFromContextUsecase.execute()
        checkDashboardAccessUsecase.execute(dashboardUUID, user)
        val allowedFields = getAllowedSortableDashboardPlaylistPageFields()
        val pageable = request.getPageRequest(allowedFields, "dashboardPlaylistUUID")
        val pageProjection = dashboardPlaylistRepository.findDashboardPlaylistPage(dashboardUUID, pageable)

        val pageItems = pageProjection.content.map {
            DashboardPlaylistPageApiModel(
                dashboardPlaylistUUID = it.dashboardPlaylistUUID,
                playlistName = it.playlistName,
                playlistCoverUUID = it.playlistCoverUUID,
                playlistActive = it.playlistActive,
                playlistDuration = it.playlistDuration ?: 0.0000,
                playlistUpdate = it.playlistUpdate
            )
        }

        return pageProjection.getPageResponseApiModel(pageItems)
    }

    private fun getAllowedSortableDashboardPlaylistPageFields() : Set<String> {
        return setOf(
            "playlistName",
            "playlistDuration",
            "playlistUpdate",
            "playlistActive"
        )
    }

}