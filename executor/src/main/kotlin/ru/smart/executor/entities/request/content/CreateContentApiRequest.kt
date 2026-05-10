package ru.smart.executor.entities.request.content

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.entities.ContentCategoryEnum
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.executor.validators.annotations.date.ValidDateFormat
import java.util.UUID
import javax.validation.constraints.Min
import javax.validation.constraints.DecimalMin
import javax.validation.constraints.NotBlank
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

data class CreateContentApiRequest(

    @Schema(description = "Dashboard content name", required = true)
    @field:NotBlank
    @field:Size(max = 255)
    val contentName: String,

    @Schema(description = "Content group uuid", required = true)
    @field:NotNull
    val groupUUID: UUID,

    @Schema(description = "Content client uuid", required = true)
    val clientUUID: UUID? = null,

    @Schema(description = "Dashboard content category", required = true)
    @field:NotNull
    val contentCategory: ContentCategoryEnum,

    @Schema(description = "Content duration milliseconds", required = true)
    @field:NotNull
    @field:DecimalMin("0.0001", inclusive = true)
    val contentDuration: Double,

    @Schema(description = "Content width", required = true)
    @field:NotNull
    @field:Min(1)
    val contentWidth: Int,

    @Schema(description = "Content height", required = true)
    @field:NotNull
    @field:Min(1)
    val contentHeight: Int,

    @Schema(description = "View fullscreen", required = true)
    val viewFullscreen: Boolean = false,

    @Schema(description = "Content start date", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @ValidDateFormat(fieldName = "contentStartDateTime")
    val contentStartDateTime: String? = null,

    @Schema(description = "Content end date", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    @ValidDateFormat(fieldName = "contentEndDateTime")
    val contentEndDateTime: String? = null,

    @Schema(description = "Временная зона клиента", required = false, example = ApiModelConstants.DATE_ISO_EXAMPLE)
    val timeZone: String = "Asia/Bishkek",

    @Schema(description = "Playlist UUIDs", required = false)
    val playlistUUIDs: List<UUID>? = listOf()

)