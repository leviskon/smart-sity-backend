package ru.smart.executor.domain.content.projections

import ru.smart.common.entities.ContentCategoryEnum
import java.sql.Timestamp
import java.util.*

interface DashboardContentPageProjection {
    val contentUUID: UUID
    val coverUUID: UUID
    val fileUUID: UUID
    val contentName: String
    val contentCategory: ContentCategoryEnum
    val contentWidth: Int
    val contentHeight: Int
    val contentDuration: Long
    val groupName: String?
    val clientName: String?
    val contentStartDateTime: Date?
    val contentEndDateTime: Date?
    val created: Timestamp
    val updated: Timestamp
}