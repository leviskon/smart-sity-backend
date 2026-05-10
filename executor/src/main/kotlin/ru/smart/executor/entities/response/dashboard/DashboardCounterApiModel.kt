package ru.smart.executor.entities.response.dashboard

import io.swagger.v3.oas.annotations.media.Schema

data class DashboardCounterApiModel(

    @Schema(description = "Number of active dashboard", required = true)
    val dashboardActiveCounts: Int,

    @Schema(description = "Number of not working dashboards", required = true)
    val dashboardWarnCounts: Int,

)