package ru.smart.filestorage.services

import com.google.protobuf.ByteString
import ru.smart.filestorage.entities.FileChunkApiModel

interface FileProcessService<K, V> {
    fun getFileUploadProgress(progressUUID: K) : V?

    fun getOrPutUploadProcess(
        processUUID: K,
        userUUID: String,
        clientUUID: String,
        totalBytes: Long,
    ) : V

    fun uploadFileChunkAsFile(
        processUUID: K,
        userUUID: String,
        filePath: String,
        fileChunk: FileChunkApiModel,
        fileChunkData: ByteString,
    )

    fun mergeFileChunks(
        processUUID: K,
        userUUID: String,
        filePath: String
    ) : V?

    fun uploadFileChunk(
        filePath: String,
        processUUID: K,
        fileChunk: FileChunkApiModel,
        fileChunkData: ByteString
    )
}