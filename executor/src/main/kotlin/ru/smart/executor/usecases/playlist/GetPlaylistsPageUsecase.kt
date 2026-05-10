package ru.smart.executor.usecases.playlist

import org.apache.logging.log4j.LogManager
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.dataproviders.postgres.projections.playlist.PlaylistPageProjection
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.request.playlist.GetPlaylistPageApiRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.playlist.PlaylistPageApiModel
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toPlaylistPageApiModel
import ru.smart.executor.util.page.getPageRequest
import ru.smart.executor.util.page.getPageResponseApiModel
import java.util.*

@Service
class GetPlaylistsPageUsecase(
    private val playlistRepository: PlaylistRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(
        request: GetPlaylistPageApiRequest
    ) : PageResponseApiModel<PlaylistPageApiModel> {
        logger.info("GetPlaylistsPageUsecase executing for request: $request")
        val allowedFields = getAllowedSortablePlaylistPageFields()
        val pageable = request.getPageRequest(allowedFields, "playListUUID")
        val user = getUserFromContextUsecase.execute()

        val playlistPageProjection = when(user.groupName) {
            UserGroupEnum.ADMIN -> {
                logger.info("Returning playlist page for ADMIN userUUID: ${user.userUUID}")
                getAdminPlaylistPageProjection(request, pageable)
            }
            UserGroupEnum.CLIENT -> {
                logger.info("Returning playlist page for USER with userUUID: ${user.userUUID}, clientUUID: ${user.clientUUID}")
                getUserPlaylistPageProjection(user.clientUUID, request, pageable)
            }
            else -> {
                logger.info("Returning empty playlist page for unknown user group: ${user.groupName}")
                PageImpl(emptyList(), pageable, 0)
            }
        }

        val items = playlistPageProjection.content.map { it.toPlaylistPageApiModel() }
        return playlistPageProjection.getPageResponseApiModel(items)
    }

    fun getAdminPlaylistPageProjection(
        request: GetPlaylistPageApiRequest,
        pageable: PageRequest,
    ) : Page<PlaylistPageProjection> {

        return playlistRepository.findPlaylistPage(
            dashboardType = request.dashboardType,
            dashboardUUID = request.dashboardUUID,
            playlistActive = request.playlistActive,
            search = request.search?.lowercase(),
            pageable = pageable
        )
    }

    fun getUserPlaylistPageProjection(
        clientUUID: UUID?,
        request: GetPlaylistPageApiRequest,
        pageable: PageRequest,
    ) : Page<PlaylistPageProjection> {

        return if (clientUUID != null) {
            playlistRepository.findClientPlaylistPage(
                dashboardType = request.dashboardType,
                clientUUID = clientUUID,
                dashboardUUID = request.dashboardUUID,
                playlistActive = request.playlistActive,
                search = request.search?.lowercase(),
                pageable = pageable
            )
        } else {
            PageImpl(emptyList(), pageable, 0)
        }
    }

    private fun getAllowedSortablePlaylistPageFields() : Set<String> {
        return setOf(
            "playlistName",
            "playlistContentCount",
            "playlistDuration",
            "playlistSize",
            "playlistUpdated",
            "playlistActive",
            "created",
            "updated"
        )
    }
}