package ru.smart.common.api.entities.file

import java.io.InputStream

data class FileGrpcApiRequest(
    val fileUUID: String,
    val fileInputStream: InputStream,
    val fileTotalBytes: Long,
    val originalFilename: String,
    val contentType: String,
)