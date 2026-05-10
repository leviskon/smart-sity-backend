package ru.smart.executor.entities.response.schedule

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class ScheduleModeApiModel(
    @Schema(required = true)
    val modeUUID: UUID,

    @Schema(required = true)
    val modeValue: Int,

    @Schema(required = true)
    val startTime: String,

    @Schema(required = true)
    val endTime: String,

    @Schema(required = true)
    val created: String,

    @Schema(required = true)
    val updated: String,
)