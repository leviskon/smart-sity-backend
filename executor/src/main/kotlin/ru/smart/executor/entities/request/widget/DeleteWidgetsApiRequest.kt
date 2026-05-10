package ru.smart.executor.entities.request.widget

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class DeleteWidgetsApiRequest(

    @Schema(description = "Widget UUIDs to delete", required = true)
    val widgetUUIDs: Set<UUID>

)