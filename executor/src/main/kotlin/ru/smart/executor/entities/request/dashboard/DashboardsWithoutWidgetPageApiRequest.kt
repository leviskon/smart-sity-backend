package ru.smart.executor.entities.request.dashboard

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.executor.entities.request.PageRequestApiModel
import javax.validation.constraints.NotNull

@JsonIgnoreProperties(ignoreUnknown = true)
data class DashboardsWithoutWidgetPageApiRequest(

    @Schema(description = "Search dashboard by name or code", required = false)
    val search: String? = null,

    @Schema(description = "Page, not null, default value 1", required = false, example = "1")
    @field:NotNull
    override val page: Int = 1,

    @Schema(description = "Page size, not null, default value 20", required = false, example = "20")
    @field:NotNull
    override val pageSize: Int = 20,

    @Schema(description = "Sort by", required = false)
    override val sortBy: String? = null,

    @Schema(description = "Sort order", required = false)
    override val sortOrder: String? = null,

) : PageRequestApiModel