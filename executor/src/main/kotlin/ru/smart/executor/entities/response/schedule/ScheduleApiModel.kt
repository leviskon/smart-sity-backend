package ru.smart.executor.entities.response.schedule

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class ScheduleApiModel(
    @Schema(required = true)
    val scheduleUUID: UUID,

    @Schema(required = true)
    val scheduleName: String,

    @Schema(required = true)
    val created: String,

    @Schema(required = true)
    val updated: String,
)