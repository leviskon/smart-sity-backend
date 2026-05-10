package ru.smart.executor.entities.response.content

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema

@JsonIgnoreProperties(ignoreUnknown = true)
data class ContentCounterApiModel(

    @Schema(description = "Number of media contents are active")
    val activeCount: Int,

    @Schema(description = "Number of media contents will expire in a week")
    val warningCount: Int,

    @Schema(description = "Number of media contents will start showing in a week")
    val waitingCount: Int,

)