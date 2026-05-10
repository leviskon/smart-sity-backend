package ru.smart.executor.dataproviders.postgres.projections

import ru.smart.common.entities.DashboardTypeEnum
import java.util.*

interface DashboardWithActivePlaylistUUIDProjection {

    val dashboardName: String
    val dashboardType: DashboardTypeEnum
    val playlistUUID: UUID?

}