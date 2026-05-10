package ru.smart.filestorage.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.filestorage.entities.FileUploadProcessApiModel
import ru.smart.filestorage.grpc.gen.FilesUploadStream
import ru.smart.filestorage.services.FileProcessService
import ru.smart.filestorage.util.toFileChunkApiModel

@Service
class UploadClientFileChunkUsecase(
    private val fileProcessService: FileProcessService<String, FileUploadProcessApiModel>,
) {

    @Value(value = "\${s3service.endpoint.client.file}")
    private val clientCreateEndpoint: String = "client/files"
    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: FilesUploadStream) {
        logger.info("UploadClientFileChunkUsecase executing to save file chunk for processUUID: ${request.progressUUID}, clientUUID: ${request.clientUUID}")

        val uploadFileProcess = fileProcessService.getOrPutUploadProcess(
            processUUID = request.progressUUID,
            userUUID = request.userUuid,
            clientUUID = request.clientUUID,
            totalBytes = request.totalBytes
        )

        if (request.fileChunk.totalChunks == 1) {
            fileProcessService.uploadFileChunkAsFile(
                processUUID = uploadFileProcess.processUUID,
                userUUID = uploadFileProcess.userUUID,
                filePath = "${uploadFileProcess.userUUID}/$clientCreateEndpoint",
                fileChunk = request.fileChunk.toFileChunkApiModel(),
                fileChunkData = request.fileChunk.chunk
            )
        } else if (request.fileChunk.totalChunks > 1) {
            fileProcessService.uploadFileChunk(
                processUUID = uploadFileProcess.processUUID,
                filePath = "${uploadFileProcess.userUUID}/$clientCreateEndpoint",
                fileChunk = request.fileChunk.toFileChunkApiModel(),
                fileChunkData = request.fileChunk.chunk
            )
        }
    }
}

