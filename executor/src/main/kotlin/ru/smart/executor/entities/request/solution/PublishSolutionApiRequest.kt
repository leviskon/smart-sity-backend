package ru.smart.executor.entities.request.solution

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.constraints.NotEmpty

@JsonIgnoreProperties(ignoreUnknown = true)
data class PublishSolutionApiRequest(
    @field:Schema(description = ApiModelConstants.Solution.Description.PUBLISH_LIST, required = true)
    @field:NotEmpty
    val dashboardUUIDs: Set<String> = setOf(),
)