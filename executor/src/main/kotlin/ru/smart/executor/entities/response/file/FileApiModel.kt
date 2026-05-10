package ru.smart.executor.entities.response.file

import com.google.protobuf.ByteString
import org.springframework.http.MediaType

data class FileApiModel(
    val fileMediaType: MediaType,
    val fileName: String,
    val content: ByteString,
    val filePath: String,
    val fileSize: Long,
)