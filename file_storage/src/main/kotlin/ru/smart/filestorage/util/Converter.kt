package ru.smart.filestorage.util

import ru.smart.common.isNotNullOrBlank
import ru.smart.filestorage.dataproviders.postgres.entities.FileS3
import ru.smart.filestorage.entities.FileApiModel
import ru.smart.filestorage.entities.FileChunkApiModel
import ru.smart.filestorage.grpc.gen.*
import java.util.*

internal fun FileUploadRequest.toFileApiModel(
    createEndpoint: String,
) : FileApiModel {
    val fileUUID = UUID.fromString(fileUuid)
    val fileExtension = filename.substringAfterLast(".")
    val fileKey = if (fileExtension.isNotNullOrBlank()) {
        "$fileUUID.$fileExtension"
    } else {
        fileUUID.toString()
    }

    return FileApiModel(
        fileContent = content.toByteArray(),
        filePath = createEndpoint,
        fileKey = fileKey
    )
}

internal fun FileUploadRequest.toFileS3(fileKey: String) = FileS3 (
    fileUUID = UUID.fromString(fileUuid),
    fileName = filename,
    fileExtension = filename.substringAfterLast("."),
    fileType = fileMediaType,
    filePath = fileKey,
    createdBy = userUuid,
    updatedBy = userUuid
)

internal fun FileUploadChunk.toFileChunkApiModel() = FileChunkApiModel(
    fileUUID = fileUuid,
    fileName = filename,
    fileMediaType = fileMediaType,
    chunkNumber = chunkIndex,
    totalChunks = totalChunks,
    totalBytes = chunk.size().toLong(),
)

internal fun FileChunkApiModel.toFileS3(userUUID: String) = FileS3(
    fileName = fileName,
    fileExtension = fileName.substringAfterLast("."),
    fileType = fileMediaType,
    filePath = "$fileUUID.${fileName.substringAfterLast(".")}",
    createdBy = userUUID,
    updatedBy = userUUID,
    fileUUID = UUID.fromString(fileUUID)
)