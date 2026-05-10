package ru.smart.common.api.entities.file

data class FilesUploadStreamGrpcApiRequest(
    val clientUUID: String,
    val userUUID: String,
    val totalBytes: Long,
    val processUUID: String,
    val files: List<FileGrpcApiRequest>
)