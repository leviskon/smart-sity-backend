package ru.smart.executor.entities.request.schedule

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.common.api.entities.ApiModelConstants.TIME_FORMAT_EXAMPLE
import ru.smart.common.api.entities.ApiModelConstants.TIME_REGEX
import javax.validation.constraints.Max
import javax.validation.constraints.Min
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Pattern

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreateScheduleModeRequest(
    @field:Min(ApiModelConstants.Schedule.MODE_TYPE_MIN)
    @field:Max(ApiModelConstants.Schedule.MODE_TYPE_MAX)
    @Schema(required = true)
    val modeValue: Int = -1,

    @Schema(required = true, example = TIME_FORMAT_EXAMPLE)
    @field:NotBlank
    @field:Pattern(regexp = TIME_REGEX, message = "{validation.schedule.invalid.time.format}")
    val startTime: String = "",

    @Schema(required = true, example = TIME_FORMAT_EXAMPLE)
    @field:NotBlank
    @field:Pattern(regexp = TIME_REGEX, message = "{validation.schedule.invalid.time.format}")
    val endTime: String = "",
)