package ru.smart.executor.entities.request.solution

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.entities.request.PageRequestApiModel

@JsonIgnoreProperties(ignoreUnknown = true)
data class SolutionPageApiRequest(
    @Schema(description = ApiModelConstants.Solution.Description.SEARCH, required = false)
    val search: String? = null,

    @Schema(description = ApiModelConstants.Pageable.PAGE, required = false)
    override val page: Int = 1,

    @Schema(description = ApiModelConstants.Pageable.PAGE_SIZE, required = false)
    override val pageSize: Int = 20,

    @Schema(description = ApiModelConstants.Pageable.SORT_BY, required = false)
    override val sortBy: String? = "updated",

    @Schema(description = ApiModelConstants.Pageable.SORT_ORDER, required = false)
    override val sortOrder: String? = "desc"
) : PageRequestApiModel