package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping
import ru.smart.executor.entities.request.playlist.*
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.content.ContentApiModel
import ru.smart.executor.entities.response.playlist.PlaylistApiModel
import ru.smart.executor.entities.response.playlist.PlaylistContentApiModel
import ru.smart.executor.entities.response.playlist.PlaylistDetailApiModel
import ru.smart.executor.entities.response.playlist.PlaylistPageApiModel
import ru.smart.executor.services.PlaylistService
import java.util.UUID
import javax.validation.Valid

@RestController
@RequestMapping("/smart-city/api/v1/playlists")
class PlaylistController(
    private val playlistService: PlaylistService,
) {

    private  val logger = LogManager.getLogger(this::class.java)

    @GetMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Get all playlists", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('USER.UPDATE_BY_ADMIN')")
    fun getPlaylists(
        @RequestHeader header: HttpHeaders,
    ) : List<PlaylistApiModel> {
        logger.info("Host ${header.host} has got GET 'Get all playlists'")
        val playlistApiModels = playlistService.getPlaylists()
        logger.info("Send response after created playlist. List<PlaylistApiModel>: $playlistApiModels")
        return playlistApiModels
    }

    @PostMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Create playlist", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.CREATE')")
    fun createPlaylist(
        @Valid @RequestBody request: CreatePlaylistApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : PlaylistDetailApiModel {
        logger.info("Host ${header.host} has got POST 'Create playlist' request body: $request")
        val playlistApiModel = playlistService.createDashboardPlaylist(request)
        logger.info("Send response after created playlist. PlaylistApiModel: $playlistApiModel")
        return playlistApiModel
    }

    @PutMapping(produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Update playlist", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.UPDATE')")
    fun updatePlaylist(
        @Valid @RequestBody request: UpdatePlaylistApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : PlaylistDetailApiModel {
        logger.info("Host ${header.host} has got PUT 'Update playlist' request body: $request")
        val playlistApiModel = playlistService.updatePlaylist(request)
        logger.info("Send response after update playlist. PlaylistApiModel: $playlistApiModel")
        return playlistApiModel
    }

    @DeleteMapping("/{playlistUUIDs}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Delete playlists", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.DELETE')")
    fun deleteDashboardPlaylist(
        @PathVariable playlistUUIDs: Set<UUID>,
        @RequestHeader header: HttpHeaders,
    ): ResponseEntity<Void> {
        logger.info("Host ${header.host} has got DELETE 'Delete dashboard playlists' by playlistUUIDs: $playlistUUIDs")
        playlistService.deletePlaylists(playlistUUIDs)
        logger.info("Send response after delete dashboard playlist. HTTP STATUS: 204 (NO CONTENT)")
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/{playlistUUID}", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Get playlist by UUID", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.READ')")
    fun getPlaylist(
        @PathVariable playlistUUID: String,
        @RequestHeader header: HttpHeaders,
    ) : PlaylistDetailApiModel {
        logger.info("Host ${header.host} has got GET 'Get dashboard playlist by playlistUUID: $playlistUUID")
        val playlistApiModel = playlistService.getPlaylist(playlistUUID)
        logger.info("Send response after get dashboard playlist. PlaylistApiModel: $playlistApiModel")
        return playlistApiModel
    }

    @GetMapping("/page", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Get playlist page", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.READ')")
    fun getPlaylistPage(
        @ModelAttribute request: GetPlaylistPageApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : PageResponseApiModel<PlaylistPageApiModel> {
        logger.info("Host ${header.host} has got GET 'Get playlist page' request: $request")
        val playlistPage = playlistService.getPlaylistPage(request)
        logger.info("Send response after get playlist page. PageResponseApiModel<PlaylistPageItemApiModel>: $playlistPage")
        return playlistPage
    }

    @PostMapping("/copy", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Copy playlist", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.UPDATE')")
    fun copyPlaylist(
        @Valid @RequestBody request: CopyPlaylistApiRequest,
        @RequestHeader header: HttpHeaders,
    ): PlaylistDetailApiModel {
        logger.info("Host ${header.host} has got POST 'Copy playlists' with request: $request")
        val playlistApiModelList = playlistService.copyPlaylist(request)
        logger.info("Send response after copy playlist. PlaylistApiModels: $playlistApiModelList")
        return playlistApiModelList
    }

    @GetMapping("/{playlistUUID}/contents", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Get contents of playlist", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.READ')")
    fun getPlaylistContentPage(
        @PathVariable playlistUUID: UUID,
        @ModelAttribute request: GetPlaylistContentPageApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : PageResponseApiModel<PlaylistContentApiModel> {
        logger.info("Host ${header.host} has got GET 'Get playlist contents page' by playlistUUID: $playlistUUID")
        val playlistContentsPage = playlistService.getPlaylistContentPage(playlistUUID, request)
        logger.info("Send response after get playlist contents page. PageResponseApiModel<PlaylistPageItemApiModel>: $playlistContentsPage")
        return playlistContentsPage
    }

    @PostMapping("/{playlistUUID}/contents", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Add contents to playlist", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.UPDATE')")
    fun addPlaylistContents(
        @PathVariable playlistUUID: UUID,
        @RequestBody request: AddPlaylistContentsApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got POST 'Add contents to playlist' by playlistUUID: $playlistUUID with request: $request")
        playlistService.addPlaylistContents(playlistUUID, request)
        logger.info("Send response after add contents to playlist.  HTTP STATUS: 201 (CREATED)")
        return ResponseEntity.status(HttpStatus.CREATED).build()
    }

    @PutMapping("/{playlistUUID}/contents", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Update playlist content repeats", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.UPDATE')")
    fun updatePlaylistContents(
        @PathVariable playlistUUID: UUID,
        @RequestBody request: List<UpdatePlaylistContentApiRequest>,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got PUT 'Update playlist content repeats' by playlistUUID: $playlistUUID with request: $request")
        playlistService.updatePlaylistContentsRepeats(playlistUUID, request)
        logger.info("Send response after update playlist contents.  HTTP STATUS: 200 (OK)")
        return ResponseEntity.ok().build()
    }

    @GetMapping("/{playlistUUID}/contents/sort", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Get sorted playlist contents", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.READ')")
    fun getSortedPlaylistContents(
        @PathVariable playlistUUID: UUID,
        @RequestHeader header: HttpHeaders,
    ) : List<ContentApiModel> {
        logger.info("Host ${header.host} has got GET 'Get sorted playlist contents' by playlistUUID: $playlistUUID.")
        val sortedPlaylistContents = playlistService.getSortedPlaylistContents(playlistUUID)
        logger.info("Send response after get sorted playlist contents.  Response: $sortedPlaylistContents")
        return sortedPlaylistContents
    }

    @PutMapping("/{playlistUUID}/contents/sort", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Update sort of playlist contents", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.UPDATE')")
    fun updateSortPlaylistContents(
        @PathVariable playlistUUID: UUID,
        @RequestBody request: List<UpdatePlaylistContentsSortApiRequest>,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got PUT 'Update playlist contents sort' by playlistUUID: $playlistUUID with request: $request")
        playlistService.updatePlaylistContentsSort(playlistUUID, request)
        logger.info("Send response after update playlist contents sort. HTTP STATUS: 200 (OK)")
        return ResponseEntity.ok().build()
    }

    @DeleteMapping("/{playlistUUID}/contents", produces = [MediaType.APPLICATION_JSON_VALUE])
    @Operation(summary = "Delete contents from playlist", security = [SecurityRequirement(name = "bearerAuth")])
    @PreAuthorize("hasAuthority('CLIENT.DELETE')")
    fun deletePlaylistContents(
        @PathVariable playlistUUID: UUID,
        @RequestBody request: DeletePlaylistContentsApiRequest,
        @RequestHeader header: HttpHeaders,
    ) : ResponseEntity<Void> {
        logger.info("Host ${header.host} has got DELETE 'Delete contents from playlist' by playlistUUID: $playlistUUID with request: $request")
        playlistService.deletePlaylistContents(playlistUUID, request)
        logger.info("Send response after delete contents from playlist.  HTTP STATUS: 204 (NO CONTENT)")
        return ResponseEntity.noContent().build()
    }

}