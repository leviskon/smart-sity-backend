package ru.smart.executor.entities.request.schedule

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import javax.validation.constraints.NotEmpty

@JsonIgnoreProperties(ignoreUnknown = true)
data class DeleteScheduleModesRequest(
    @Schema(required = true)
    @field:NotEmpty
    val modeUUIDs: List<String> = listOf(),
)