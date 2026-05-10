package ru.smart.executor.entities.request.schedule

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreateScheduleRequest(
    @Schema(required = true)
    @field:NotBlank
    @field:Size(max = ApiModelConstants.Schedule.NAME_MAX_LENGTH)
    val scheduleName: String = "",
)

