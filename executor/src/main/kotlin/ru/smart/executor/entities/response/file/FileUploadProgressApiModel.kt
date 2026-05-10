package ru.smart.executor.entities.response.file

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.grpc.gen.FileUploadStatus

@JsonIgnoreProperties(ignoreUnknown = true)
data class FileUploadProgressApiModel(
    @Schema(description = "Process UUID of upload file", required = true)
    val processUUID: String,

    @Schema(description = "Status of upload file", required = true)
    val status: FileUploadStatus,

    @Schema(description = "Progress percentage of the file upload process (from 0 to 100)", required = true)
    val progress: Int,

    @Schema(description = "Message of upload file process", required = true)
    val message: String,
)