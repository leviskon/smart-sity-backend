package ru.smart.executor.entities.request.schedule

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import javax.validation.constraints.NotEmpty

@JsonIgnoreProperties(ignoreUnknown = true)
data class DeleteSchedulesRequest(
    @Schema(required = true)
    @field:NotEmpty
    val scheduleUUIDs: List<String> = listOf(),
)