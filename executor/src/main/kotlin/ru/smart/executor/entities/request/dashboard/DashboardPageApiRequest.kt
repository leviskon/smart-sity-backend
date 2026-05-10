package ru.smart.executor.entities.request.dashboard

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.entities.request.PageRequestApiModel
import ru.smart.executor.validators.annotations.date.ValidDateFormat
import javax.validation.constraints.NotNull

@JsonIgnoreProperties(ignoreUnknown = true)
data class DashboardPageApiRequest(

    @Schema(description = "Search param", required = false)
    val search: String? = null,

    @Schema(description = "Dashboard type enum", required = false)
    val dashboardType: DashboardTypeEnum? = null,

    @Schema(description = "Dashboard online status", required = false)
    val dashboardIsOnline: Boolean? = null,

    @Schema(description = "Create start date filter", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @ValidDateFormat(fieldName = "startDate")
    val startDate: String? = null,

    @Schema(description = "Created end date filter", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @ValidDateFormat(fieldName = "endDate")
    val endDate: String? = null,

    @Schema(description = "Page, not null, default value 1", required = false, example = "1")
    @field:NotNull
    override val page: Int = 1,

    @Schema(description = "Page size, not null, default value 20", required = false, example = "20")
    @field:NotNull
    override val pageSize: Int = 20,

    @Schema(description = "Sort by field", required = false)
    override val sortBy: String? = "created",

    @Schema(description = "Sort order (asc or desc)", required = false)
    override val sortOrder: String? = "desc"

) : PageRequestApiModel