package ru.smart.executor.entities.request.playlist

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.executor.entities.request.PageRequestApiModel

data class GetPlaylistContentPageApiRequest(
    @Schema(description = "Search", required = false)
    val search: String?,

    @Schema(description = "Page", required = false, example = "1")
    override val page: Int = 1,

    @Schema(description = "Page size", required = false, example = "20")
    override val pageSize: Int = 20,

    @Schema(description = "Sort by", required = false)
    override val sortBy: String? = "updated",

    @Schema(description = "Sort order", required = false)
    override val sortOrder: String? = "desc",
) : PageRequestApiModel