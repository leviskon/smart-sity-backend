package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.entities.request.playlist.*
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.content.ContentApiModel
import ru.smart.executor.entities.response.playlist.PlaylistApiModel
import ru.smart.executor.entities.response.playlist.PlaylistContentApiModel
import ru.smart.executor.entities.response.playlist.PlaylistDetailApiModel
import ru.smart.executor.entities.response.playlist.PlaylistPageApiModel
import ru.smart.executor.usecases.playlist.*
import ru.smart.executor.util.convert.toPlaylistDetailApiModel
import java.util.UUID

@Service
class PlaylistService(
    private val getPlaylistsUsecase: GetPlaylistsUsecase,
    private val createPlaylistUsecase: CreatePlaylistUsecase,
    private val updatePlaylistUsecase: UpdatePlaylistUsecase,
    private val deletePlaylistsUsecase: DeletePlaylistsUsecase,
    private val getPlaylistUsecase: GetPlaylistUsecase,
    private val copyPlaylistUsecase: CopyPlaylistUsecase,
    private val getPlaylistsPageUsecase: GetPlaylistsPageUsecase,
    private val addPlaylistContentsUsecase: AddPlaylistContentsUsecase,
    private val deletePlaylistContentsUsecase: DeletePlaylistContentsUsecase,
    private val getPlaylistContentsPageUsecase: GetPlaylistContentsPageUsecase,
    private val updatePlaylistContentsUsecase: UpdatePlaylistContentsUsecase,
    private val getSortedPlaylistContentsUsecase: GetSortedPlaylistContentsUsecase,
    private val updatePlaylistContentsSortUsecase: UpdatePlaylistContentsSortUsecase,
) {

    private  val logger = LogManager.getLogger(this::class.java)

    fun getPlaylists() : List<PlaylistApiModel> {
        logger.info("PlaylistService execute GetPlaylistsUsecase for get all playlists request")
        return getPlaylistsUsecase.execute()
    }

    fun createDashboardPlaylist(
        request: CreatePlaylistApiRequest
    ) : PlaylistDetailApiModel {
        logger.info("PlaylistService execute createPlaylistUsecase with request: $request")
        return createPlaylistUsecase.execute(request).toPlaylistDetailApiModel()
    }

    fun updatePlaylist(
        request: UpdatePlaylistApiRequest
    ) : PlaylistDetailApiModel {
        logger.info("PlaylistService execute updatePlaylistUsecase with request: $request")
        return updatePlaylistUsecase.execute(request).toPlaylistDetailApiModel()
    }

    fun deletePlaylists(playlistUUIDs: Set<UUID>) {
        logger.info("PlaylistService execute DeletePlaylistsUsecase by playlistUUIDs: $playlistUUIDs")
        deletePlaylistsUsecase.execute(playlistUUIDs)
    }

    fun getPlaylist(playlistUUID: String) : PlaylistDetailApiModel {
        logger.info("PlaylistService execute getPlaylistUsecase by playlistUUID: $playlistUUID")
        return getPlaylistUsecase.execute(playlistUUID).toPlaylistDetailApiModel()
    }

    fun copyPlaylist(request: CopyPlaylistApiRequest) : PlaylistDetailApiModel {
        logger.info("PlaylistService execute copyPlaylistUsecase with request: $request")
        return copyPlaylistUsecase.execute(request).toPlaylistDetailApiModel()
    }

    fun getPlaylistPage(
        request: GetPlaylistPageApiRequest
    ) : PageResponseApiModel<PlaylistPageApiModel> {
        logger.info("PlaylistService execute GetPlaylistsPageUsecase for request: $request")
        return getPlaylistsPageUsecase.execute(request)
    }

    fun getPlaylistContentPage(
        playlistUUID: UUID,
        request: GetPlaylistContentPageApiRequest
    ) : PageResponseApiModel<PlaylistContentApiModel> {
        logger.info("PlaylistService execute GetPlaylistContentsPageUsecase by playlistUUID: $playlistUUID for request: $request")
        return getPlaylistContentsPageUsecase.execute(playlistUUID, request)
    }

    fun addPlaylistContents(
        playlistUUID: UUID,
        request: AddPlaylistContentsApiRequest
    ) {
        logger.info("PlaylistService execute AddPlaylistContentsUsecase by playlistUUID: $playlistUUID for request: $request")
        addPlaylistContentsUsecase.execute(playlistUUID, request)
    }

    fun updatePlaylistContentsRepeats(playlistUUID: UUID, request: List<UpdatePlaylistContentApiRequest>) {
        logger.info("PlaylistService execute UpdatePlaylistContentsUsecase by playlistUUID: $playlistUUID for request: $request")
        updatePlaylistContentsUsecase.execute(playlistUUID, request)
    }

    fun deletePlaylistContents(playlistUUID: UUID, request: DeletePlaylistContentsApiRequest) {
        logger.info("PlaylistService execute DeletePlaylistContentsUsecase by playlistUUID: $playlistUUID for request: $request")
        deletePlaylistContentsUsecase.execute(playlistUUID, request)
    }

    fun getSortedPlaylistContents(playlistUUID: UUID) : List<ContentApiModel> {
        logger.info("PlaylistService execute GetSortedPlaylistContentsUsecase by playlistUUID: $playlistUUID")
        return getSortedPlaylistContentsUsecase.execute(playlistUUID)
    }

    fun updatePlaylistContentsSort(playlistUUID: UUID, request: List<UpdatePlaylistContentsSortApiRequest>) {
        logger.info("PlaylistService execute UpdatePlaylistContentsSortUsecase by playlistUUID: $playlistUUID for request: $request")
        updatePlaylistContentsSortUsecase.execute(playlistUUID, request)
    }

}