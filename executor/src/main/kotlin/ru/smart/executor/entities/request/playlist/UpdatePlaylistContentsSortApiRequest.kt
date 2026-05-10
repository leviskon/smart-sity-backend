package ru.smart.executor.entities.request.playlist

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID
import javax.validation.constraints.Min
import javax.validation.constraints.NotNull

@JsonIgnoreProperties(ignoreUnknown = true)
data class UpdatePlaylistContentsSortApiRequest(
    @Schema(description = "Content UUID to show")
    @field:NotNull
    val contentUUID: UUID,

    @Schema(description = "Sort index")
    @field:NotNull
    @field:Min(0)
    val sortOrder: Int,
)