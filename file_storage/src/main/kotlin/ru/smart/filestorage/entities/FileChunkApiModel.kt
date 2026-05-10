package ru.smart.filestorage.entities

data class FileChunkApiModel(
    val fileUUID: String,
    val fileName: String,
    val fileMediaType: String,
    val chunkNumber: Int,
    val totalChunks: Int,
    val totalBytes: Long,
)