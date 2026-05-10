package ru.smart.executor.entities.request.schedule

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class AddScheduleToDashboardsRequest(
    val dashboardUUIDs: List<String> = listOf(),
)