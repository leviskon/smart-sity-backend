package ru.smart.executor.usecases.file

import com.google.protobuf.ByteString
import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import ru.smart.common.SmartInternalErrorException
import ru.smart.common.rpc.toCauseInfo
import ru.smart.executor.dataproviders.grpc.FileGRPCClient
import ru.smart.common.api.entities.file.FilesUploadStreamGrpcApiRequest
import ru.smart.common.api.entities.file.FileUploadProgressApiModel
import ru.smart.filestorage.grpc.gen.FileUploadRequest
import ru.smart.filestorage.grpc.gen.FilesResponse
import java.util.UUID
import java.util.concurrent.CompletableFuture

@Service
class UploadClientFilesUsecase(
    private val fileGRPCClient: FileGRPCClient,
) {

    private val logger = LogManager.getLogger(this.javaClass)

    fun execute(
        clientUUID: UUID,
        coverFile: MultipartFile,
        contentFile: MultipartFile
    ) : FilesResponse {
        logger.info("UploadClientFilesUsecase executing for request: contentClientUUID=$clientUUID")

        val contentFileRequest = createFileUploadRequest(clientUUID, contentFile)
        val coverFileRequest = createFileUploadRequest(clientUUID, coverFile)

        return fileGRPCClient.uploadClientFiles(
            contentFileRequest = contentFileRequest,
            coverFileRequest = coverFileRequest,
        )
    }

    fun executeAsync(
        request: FilesUploadStreamGrpcApiRequest,
        coverFile: MultipartFile,
        contentFile: MultipartFile
    ) : CompletableFuture<FileUploadProgressApiModel> {
        logger.info("UploadClientFilesUsecase async executing file upload with processUUID=${request.processUUID}")
        val responseFuture = fileGRPCClient.uploadClientFileStream(request)
        return responseFuture.thenApply { response ->
            FileUploadProgressApiModel(
                processUUID = response.progressUUID,
                status = response.status,
                progress = response.progress,
                message = response.message
            )
        }.exceptionally { ex ->
            logger.error("Error during UploadClientFilesUsecase async file upload: ${ex.message}", ex)
            throw SmartInternalErrorException(ex.localizedMessage, ex.toCauseInfo())
        }
    }

    private fun createFileUploadRequest(clientUUID: UUID, file: MultipartFile): FileUploadRequest {
        return FileUploadRequest.newBuilder()
            .setFileUuid(UUID.randomUUID().toString())
            .setUserUuid(clientUUID.toString())
            .setFileMediaType(file.contentType)
            .setFilename(file.originalFilename)
            .setContent(ByteString.copyFrom(file.bytes))
            .build()
    }
}
