package ru.smart.executor.entities.response.flights

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.JsonNode
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants

@JsonIgnoreProperties(ignoreUnknown = true)
data class FlightsResponse(
    @Schema(description = "Flights uuid", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val uuid: String,

    @Schema(description = "Flights kg", required = false)
    val kg: JsonNode? = null,

    @Schema(description = "Flights ru", required = false)
    val ru: JsonNode? = null,

    @Schema(description = "Flights en", required = false)
    val en: JsonNode? = null,

    @Schema(description = "Created flights datetime", required = false)
    val created: String,

    @Schema(description = "Updated flights datetime", required = false)
    val updated: String,
)