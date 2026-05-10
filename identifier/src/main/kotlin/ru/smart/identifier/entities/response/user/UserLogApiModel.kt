package ru.smart.identifier.entities.response.user

import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.format.annotation.DateTimeFormat
import ru.smart.common.logger.LogEventTypeEnum

data class UserLogApiModel(

    @Schema(description = "Event", required = true)
    val logEventType: LogEventTypeEnum,

    @Schema(description = "Payload", required = false)
    val logPayload: String,

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME, pattern = "yyyy-MM-dd HH:mm:ss")
    val logCreated: String

)
