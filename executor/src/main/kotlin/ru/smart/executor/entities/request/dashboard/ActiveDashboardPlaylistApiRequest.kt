package ru.smart.executor.entities.request.dashboard

import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID
import javax.validation.constraints.NotNull

class ActiveDashboardPlaylistApiRequest(

    @Schema(description = "Dashboard playlist UUID", required = true)
    @field:NotNull
    val dashboardPlaylistUUID: UUID

)