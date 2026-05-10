package ru.smart.filestorage.entities

import ru.smart.common.entities.FileProcessMessageEnum
import ru.smart.common.grpc.gen.FileUploadStatus

data class FileUploadProcessApiModel(
    val processUUID: String,
    val clientUUID: String,
    val userUUID: String,
    var receivedBytes: Long = 0,
    val totalBytes: Long,
    var progress: Int = 10,
    var processStatus: FileUploadStatus,
    var processMessage: FileProcessMessageEnum = FileProcessMessageEnum.PROCESSING,
    val fileChunks: MutableMap<String, MutableSet<FileChunkApiModel>> = mutableMapOf()
)
