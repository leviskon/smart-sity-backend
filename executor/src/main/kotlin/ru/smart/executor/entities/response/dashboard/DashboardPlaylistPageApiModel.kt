package ru.smart.executor.entities.response.dashboard

import com.fasterxml.jackson.annotation.JsonFormat
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants
import java.util.*

data class DashboardPlaylistPageApiModel(

    @Schema(description = "Dashboard playlist UUID")
    val dashboardPlaylistUUID: UUID,

    @Schema(description = "Content name")
    val playlistName: String,

    @Schema(description = "Cover UUID")
    val playlistCoverUUID: UUID?,

    @Schema(description = "Content duration")
    val playlistDuration: Double,

    @Schema(description = "Is active dashboard playlist")
    val playlistActive: Boolean,

    @Schema(description = "Updated playlist", example = ApiModelConstants.DATE_TIME_EXAMPLE)
    @JsonFormat(pattern = ApiModelConstants.DATE_TIME_FORMAT, timezone = ApiModelConstants.TIMEZONE)
    val playlistUpdate: Date

)