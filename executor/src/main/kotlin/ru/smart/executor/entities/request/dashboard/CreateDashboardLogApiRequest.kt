package ru.smart.executor.entities.request.dashboard

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.DashboardLogEventTypeEnum
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.validators.annotations.date.ValidDateFormat
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Pattern

@JsonIgnoreProperties(ignoreUnknown = true)
data class CreateDashboardLogApiRequest(

    @Schema(description = "Dashboard log event type", required = true)
    @field:NotNull
    val logEventType: DashboardLogEventTypeEnum,

    @Schema(description = "Content UUID. Optional field", required = false)
    @field:Pattern(regexp = ApiModelConstants.UUID_REGEX, message = "{validation.invalid.format}")
    val contentUUID: String? = null,

    @Schema(description = "File UUID. Optional field", required = false)
    @field:Pattern(regexp = ApiModelConstants.UUID_REGEX, message = "{validation.invalid.format}")
    val fileUUID: String? = null,

    @Schema(description = "Content show date", required = false)
    @ValidDateFormat(
        fieldName = "logContentShowDate",
        dateFormatPattern = ApiModelConstants.DATE_ISO_FORMAT
    )
    val logContentShowDate: String? = null,

    @Schema(description = "Dashboard log event payload", required = true)
    @field:NotBlank
    var logPayload: String,

)