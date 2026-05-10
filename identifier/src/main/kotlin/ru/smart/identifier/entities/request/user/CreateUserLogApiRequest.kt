package ru.smart.identifier.entities.request.user

import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.logger.LogEventTypeEnum
import javax.validation.constraints.NotNull
import javax.validation.constraints.Size

data class CreateUserLogApiRequest(

    @Schema(description = "User UUID", required = true)
    @field:NotNull
    @field:Size(max = 255)
    val userUUID: String,

    @Schema(description = "Event", required = true)
    @field:NotNull
    val logEventType: LogEventTypeEnum,

    @Schema(description = "User phone", required = false)
    val logPayload: String

)
