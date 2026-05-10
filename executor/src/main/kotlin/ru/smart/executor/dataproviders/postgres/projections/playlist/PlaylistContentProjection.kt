package ru.smart.executor.dataproviders.postgres.projections.playlist

import ru.smart.common.entities.DashboardContentTypeEnum
import ru.smart.common.entities.FileTypeEnum
import java.sql.Timestamp
import java.util.*

interface PlaylistContentProjection {

    val playlistContentUUID: UUID
    val contentName: String
    val coverUUID: UUID
    var fileType: FileTypeEnum
    val contentRepeat: Int
    val contentDuration: Double
    val contentWidth: Int
    val contentHeight: Int
    val contentType: DashboardContentTypeEnum
    val contentSize: Long
    val contentStartDateTime: Timestamp?
    val contentEndDateTime: Timestamp?
    val created: Timestamp?
    val updated: Timestamp?
}