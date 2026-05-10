package ru.smart.executor.entities.request.content

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.validators.annotations.date.ValidDateFormat
import java.util.*
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

@JsonIgnoreProperties(ignoreUnknown = true)
data class UpdateContentApiRequest(

    @Schema(description = "Dashboard content UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val contentUUID: UUID,

    @Schema(description = "Dashboard content name Size(max = 255)", required = true)
    @field:NotBlank
    @field:Size(max = 255)
    var contentName: String,

    @Schema(description = "Dashboard content start date", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @field:ValidDateFormat(fieldName = "contentStartDateTime")
    val contentStartDateTime: String? = null,

    @Schema(description = "Dashboard content end date", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @field:ValidDateFormat(fieldName = "contentEndDateTime")
    val contentEndDateTime: String? = null,

    ) {
    init {
        contentName = contentName.trim()
    }
}