package ru.smart.executor.entities.request.playlist

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.executor.entities.request.PageRequestApiModel
import java.util.*
import javax.validation.constraints.NotNull

data class GetPlaylistPageApiRequest(

    @Schema(description = "Dashboard type filter", required = false)
    val dashboardType: DashboardTypeEnum? = null,

    @Schema(description = "Dashboard UUID to find playlists that are not in the dashboard", required = false)
    val dashboardUUID: UUID? = null,

    @Schema(description = "Active filter of playlists", required = false)
    val playlistActive: Boolean? = null,

    @Schema(description = "Search by playlist name and dashboard code", required = false)
    val search: String? = null,

    @Schema(description = "Page, not null, default value 1", required = false, example = "1")
    @field:NotNull
    override val page: Int = 1,

    @Schema(description = "Page size, not null, default value 20", required = false, example = "20")
    @field:NotNull
    override val pageSize: Int = 20,

    @Schema(description = "Sort by field", required = false)
    override val sortBy: String? = "updated",

    @Schema(description = "Sort order (asc or desc)", required = false)
    override val sortOrder: String? = "desc"

) : PageRequestApiModel