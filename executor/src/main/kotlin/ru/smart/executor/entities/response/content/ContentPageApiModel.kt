package ru.smart.executor.entities.response.content

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class ContentPageApiModel(

    @Schema(description = "Dashboard content UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val contentUUID: UUID,

    @Schema(description = "Cover UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val coverUUID: UUID,

    @Schema(description = "Video file of content", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val fileUUID: UUID,

    @Schema(description = "Dashboard content name", required = true)
    val contentName: String,

    @Schema(description = "Content category name", required = true)
    val contentCategory: String,

    @Schema(description = "Content group name", required = true)
    val groupName: String? = null,

    @Schema(description = "Content height in px", required = true)
    val contentHeight: Int,

    @Schema(description = "Content width in px", required = true)
    val contentWidth: Int,

    @Schema(description = "Content duration in seconds", required = true)
    val contentDuration: Long,

    @Schema(description = "Content client name", required = true)
    val clientName: String? = null,

    @Schema(description = "Content start date", required = false, example = ApiModelConstants.DATE_EXAMPLE)
    val contentStartDateTime: String? = null,

    @Schema(description = "Content end date", required = false, example = ApiModelConstants.DATE_EXAMPLE)
    val contentEndDateTime: String? = null,

    @Schema(description = "Created date time", required = true, example = ApiModelConstants.DATE_TIME_EXAMPLE)
    //@field:JsonFormat(pattern = ApiModelConstants.DATE_TIME_FORMAT, timezone = ApiModelConstants.TIMEZONE)
    //val created: Date,
    val created: String,

    @Schema(description = "Updated date time", required = true, example = ApiModelConstants.DATE_TIME_EXAMPLE)
    //@field:JsonFormat(pattern = ApiModelConstants.DATE_TIME_FORMAT, timezone = ApiModelConstants.TIMEZONE)
    //val updated: Date
    val updated: String

)