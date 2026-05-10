package ru.smart.executor.entities.response.solution

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.executor.entities.request.solution.SolutionBlockApiModel
import ru.smart.executor.entities.response.setting.SettingApiModel
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class DashboardSolutionApiModel(
    @field:Schema(required = true)
    val dashboardUUID: UUID,

    @field:Schema(required = true)
    val dashboardName: String,

    @field:Schema(required = true)
    val dashboardType: DashboardTypeEnum,

    @field:Schema(required = true)
    val settings: List<SettingApiModel>? = null,

    @field:Schema(description = ApiModelConstants.Solution.Description.SOLUTION_BLOCK, required = false)
    val solution: SolutionBlockApiModel?,
)