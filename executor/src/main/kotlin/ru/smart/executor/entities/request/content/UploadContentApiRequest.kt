package ru.smart.executor.entities.request.content

import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.web.bind.annotation.RequestParam
import ru.smart.common.identity.UserGroupEnum
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

data class UploadContentApiRequest (

    @Schema(description = "User UUID", required = true)
    @field:NotNull
    @field:Size(max = 255)
    val userUUID: String,

    @Schema(description = "description", required = false)
    val description: String?,

    @Schema(description = "coordinates", required = false)
    val coordinates: String?,

    @Schema(description = "categories", required = false)
    val categories: String?

)