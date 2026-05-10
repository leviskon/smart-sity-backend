package ru.smart.executor.entities.request.content

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.ContentCategoryEnum
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.entities.request.PageRequestApiModel
import ru.smart.executor.validators.annotations.date.ValidDateFormat

data class ContentPageApiRequest(

    @Schema(description = "Search", required = false)
    val search: String? = null,

    @Schema(description = "Content start date", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @field:ValidDateFormat(fieldName = "startDate")
    val startDate: String? = null,

    @Schema(description = "Content end date", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @field:ValidDateFormat(fieldName = "endDate")
    val endDate: String? = null,

    @Schema(description = "Selected dashboard content categories", required = false)
    val selectedCategories: Set<ContentCategoryEnum>? = null,

    @Schema(description = "Selected dashboard content group UUIDs", required = false)
    val selectedGroups: Set<String>? = null,

    @Schema(description = "Selected client UUID", required = false)
    val clientUUID: String? = null,

    @Schema(description = "Playlist UUID. Excludes from the response content that is in the specified playlist", required = false)
    val playlistUUID: String? = null,

    @Schema(description = "Search", required = true, example = "1")
    override val page: Int = 1,

    @Schema(description = "Page size", required = true, example = "20")
    override val pageSize: Int = 20,

    @Schema(description = "Sort by", required = false)
    override val sortBy: String? = "created",

    @Schema(description = "Sort order", required = false)
    override val sortOrder: String? = "desc"

) : PageRequestApiModel