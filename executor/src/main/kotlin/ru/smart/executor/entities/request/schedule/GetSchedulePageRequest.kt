package ru.smart.executor.entities.request.schedule

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.entities.request.PageRequestApiModel
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class GetSchedulePageRequest(
    @field:Size(max = ApiModelConstants.Schedule.NAME_MAX_LENGTH)
    val search: String? = null,
    override val page: Int = 1,
    override val pageSize: Int = 20,
    override val sortBy: String = "updated",
    override val sortOrder: String = "desc",
) : PageRequestApiModel