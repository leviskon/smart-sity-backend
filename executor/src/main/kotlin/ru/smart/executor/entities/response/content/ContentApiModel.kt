package ru.smart.executor.entities.response.content

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import ru.smart.common.entities.DashboardContentTypeEnum
import ru.smart.common.entities.FileTypeEnum
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class ContentApiModel(
    val contentUUID: UUID,
    val contentName: String,
    val coverUUID: UUID,
    val fileUUID: UUID,
    val fileType: FileTypeEnum,
    val contentType: DashboardContentTypeEnum,
    val contentWidth: Int,
    val contentHeight: Int,
    val contentSize: Long,
    val contentDuration: Double,
)