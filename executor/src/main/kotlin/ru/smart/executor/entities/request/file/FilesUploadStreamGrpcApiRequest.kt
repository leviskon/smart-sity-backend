package ru.smart.executor.entities.request.file

@Deprecated("ru.smart.common.api.entities.file.FilesUploadStreamGrpcApiRequest")
data class FilesUploadStreamGrpcApiRequest(
    val clientUUID: String,
    val userUUID: String,
    val totalBytes: Long,
    val processUUID: String,
    val files: List<FileGrpcApiRequest>
)