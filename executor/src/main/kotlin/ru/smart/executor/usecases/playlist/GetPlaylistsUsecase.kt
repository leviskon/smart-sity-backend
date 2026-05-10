package ru.smart.executor.usecases.playlist

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.response.playlist.PlaylistApiModel
import ru.smart.executor.util.convert.toPlaylistApiModel

@Service
class GetPlaylistsUsecase(
    private val playlistRepository: PlaylistRepository
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : List<PlaylistApiModel> {
        logger.info("GetPlaylistsUsecase executing to get all active playlists")

        val playlists = playlistRepository.findAllByPlaylistDeletedFalse()

        return playlists.map { it.toPlaylistApiModel() }
    }

}