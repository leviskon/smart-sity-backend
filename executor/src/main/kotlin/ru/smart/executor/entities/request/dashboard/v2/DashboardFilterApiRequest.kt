package ru.smart.executor.entities.request.dashboard.v2

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.entities.request.PageRequestApiModel
import ru.smart.executor.validators.annotations.date.ValidDateFormat
import javax.validation.constraints.NotNull

data class DashboardFilterApiRequest(
    @Schema(description = "Search by name", required = false)
    val search: String? = null,

    @Schema(description = "Dashboard online status", required = false)
    val dashboardIsOnline: Boolean? = null,

    @Schema(description = "Min width range", required = false)
    val minWidth: Int? = null,

    @Schema(description = "Max width range", required = false)
    val maxWidth: Int? = null,

    @Schema(description = "Min height range", required = false)
    val minHeight: Int? = null,

    @Schema(description = "Max height range", required = false)
    val maxHeight: Int? = null,

    @Schema(description = "Create start date filter", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @ValidDateFormat(
        fieldName = "startDate",
        dateFormatPattern = ApiModelConstants.DATE_ISO_FORMAT
    )
    val startDate: String? = null,

    @Schema(description = "Created end date filter", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @ValidDateFormat(
        fieldName = "endDate",
        dateFormatPattern = ApiModelConstants.DATE_ISO_FORMAT
    )
    val endDate: String? = null,

    @Schema(description = "Page, not null, default value 1", required = false, example = "1")
    @field:NotNull
    override val page: Int = 1,

    @Schema(description = "Page size, not null, default value 20", required = false, example = "20")
    @field:NotNull
    override val pageSize: Int = 20,

    @Schema(description = "Sort by field", required = false)
    override val sortBy: String? = null,

    @Schema(description = "Sort order (asc or desc)", required = false)
    override val sortOrder: String? = null

) : PageRequestApiModel