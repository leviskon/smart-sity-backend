package ru.smart.executor.dataproviders.grpc

import com.google.protobuf.ByteString
import io.grpc.stub.StreamObserver
import org.springframework.stereotype.Service
import ru.smart.common.*
import ru.smart.common.grpc.gen.UuidRequestMsg
import ru.smart.common.rpc.toCauseInfo
import ru.smart.common.logger.ServiceCustomLogger
import ru.smart.common.rpc.MobileChannel
import ru.smart.common.api.entities.file.FileUploadProgressApiModel
import ru.smart.common.api.entities.file.FilesUploadStreamGrpcApiRequest
import ru.smart.filestorage.grpc.gen.FileResponse
import ru.smart.filestorage.grpc.gen.FileServiceGrpc
import ru.smart.filestorage.grpc.gen.FileUploadChunk
import ru.smart.filestorage.grpc.gen.FileUploadProcessResponse
import ru.smart.filestorage.grpc.gen.FileUploadRequest
import ru.smart.filestorage.grpc.gen.FilesResponse
import ru.smart.filestorage.grpc.gen.FilesUploadRequest
import ru.smart.filestorage.grpc.gen.FilesUploadStream
import ru.smart.filestorage.grpc.gen.StartUploadProgressRequest
import ru.smart.filestorage.grpc.gen.UuidsRequestMsg
import java.util.concurrent.CompletableFuture

@Service
class FileGRPCClient(
    channel: MobileChannel.FileStorage
) {
    private val LOG = ServiceCustomLogger.getLogger(this::class.java)
    private val fileServiceGRPC = FileServiceGrpc.newBlockingStub(channel.grpcChannel)
    private val grpcChannel = channel.grpcChannel

    @Throws(SmartInternalErrorException::class)
     fun uploadUserFile(
         fileUUID: String,
         userUUID: String,
         fileMediaType: String,
         userFileName: String,
         userFileContent: ByteString
     ): String {

         try {
             val uploadRequest = FileUploadRequest
                 .newBuilder()
                 .setFileUuid(fileUUID)
                 .setUserUuid(userUUID)
                 .setFileMediaType(fileMediaType)
                 .setFilename(userFileName)
                 .setContent(userFileContent)
                 .build()

             val fileUploadResponse = fileServiceGRPC.uploadUserFile(uploadRequest)

             LOG.info("Execute FileGRPCClient.uploadUserFile. request: $userFileName")

             return fileUploadResponse.uuid
         } catch (ex: Exception) {
             LOG.error("Error FileGRPCClient.uploadUserFile: ${ex.localizedMessage}")
             throw SmartInternalErrorException(
                 ex.localizedMessage,
                 ex.toCauseInfo()
             )
         }

    }

    fun uploadClientFiles(
        contentFileRequest: FileUploadRequest,
        coverFileRequest: FileUploadRequest,
    ) : FilesResponse {
        LOG.info("FileGRPCClient.uploadClientFiles executing for request: contentFileRequest, coverFileRequest")
        try {

            val clientFilesRequest = FilesUploadRequest
                .newBuilder()
                .setContent(contentFileRequest)
                .setCover(coverFileRequest)
                .build()

            return fileServiceGRPC.uploadClientFiles(clientFilesRequest)
        } catch (ex: Exception) {
            LOG.error("Error FileGRPCClient.uploadClientFiles: ${ex.localizedMessage}")
            throw SmartInternalErrorException(
                ex.localizedMessage,
                ex.toCauseInfo()
            )
        }

    }

    fun deleteClientFiles(uuidsRequestMsg: UuidsRequestMsg) {
        LOG.info("FileGRPCClient.deleteClientFiles executing for request: $uuidsRequestMsg")

        try {
            fileServiceGRPC.deleteClientFilesByUUIDs(uuidsRequestMsg)
            LOG.info("FileGRPCClient.deleteClientFiles executed.")
        } catch (ex: Exception) {
            LOG.error("Error FileGRPCClient.deleteClientFiles: ${ex.localizedMessage}")
            throw SmartInternalErrorException(
                ex.localizedMessage,
                ex.toCauseInfo()
            )
        }
    }

    @Throws(SmartInternalErrorException::class)
    fun downloadClientFile(
        fileUUID: String
    ): FileResponse {
        LOG.info("FileGRPCClient executing DownloadClientFile by fileUUID: $fileUUID")
        try {
            val downloadRequest = UuidRequestMsg
                .newBuilder()
                .setUuid(fileUUID)
                .build()

            val fileDownloadResponse = fileServiceGRPC.getClientFileByUUID(downloadRequest)
            return fileDownloadResponse
        } catch (ex: Exception) {

            LOG.error("Error FileGRPCClient.downloadClientFile: ${ex.localizedMessage}")
            throw SmartInternalErrorException(
                ex.localizedMessage,
                ex.toCauseInfo()
            )
        }

    }

    fun uploadFile(
        fileUUID: String,
        userUUID: String,
        fileMediaType: String,
        userFileName: String,
        userFileContent: ByteString
    ) : FileResponse {
        LOG.info("FileGRPCClient.uploadFile executing UploadFile by fileUUID: $fileUUID")
        try {
            val uploadRequest = FileUploadRequest
                .newBuilder()
                .setFileUuid(fileUUID)
                .setUserUuid(userUUID)
                .setFileMediaType(fileMediaType)
                .setFilename(userFileName)
                .setContent(userFileContent)
                .build()

            val fileUploadResponse = fileServiceGRPC.uploadFile(uploadRequest)

            LOG.info("Execute FileGRPCClient.uploadFile. request: $userFileName")

            return fileUploadResponse
        } catch (ex: Exception) {
            LOG.error("Error FileGRPCClient.uploadFile: ${ex.localizedMessage}")
            throw SmartInternalErrorException(
                ex.localizedMessage,
                ex.toCauseInfo()
            )
        }
    }

    fun updateFile(
        fileUUID: String,
        userUUID: String,
        fileMediaType: String,
        userFileName: String,
        userFileContent: ByteString
    ) : FileResponse {
        LOG.info("FileGRPCClient.updateFile executing UpdateFile by fileUUID: $fileUUID")
        try {
            val uploadRequest = FileUploadRequest
                .newBuilder()
                .setFileUuid(fileUUID)
                .setUserUuid(userUUID)
                .setFileMediaType(fileMediaType)
                .setFilename(userFileName)
                .setContent(userFileContent)
                .build()

            val fileUploadResponse = fileServiceGRPC.updateFile(uploadRequest)

            LOG.info("Execute FileGRPCClient.updateFile. Response file UUID: ${fileUploadResponse.uuid}")

            return fileUploadResponse
        } catch (ex: Exception) {
            LOG.error("Error FileGRPCClient.updateFile: ${ex.localizedMessage}")
            throw SmartInternalErrorException(
                ex.localizedMessage,
                ex.toCauseInfo()
            )
        }
    }

    fun downloadFile(
        fileUUID: String
    ) : FileResponse {
        LOG.info("FileGRPCClient.downloadFile executing DownloadFile by fileUUID: $fileUUID")
        try {
            val downloadRequest = UuidRequestMsg
                .newBuilder()
                .setUuid(fileUUID)
                .build()

            return fileServiceGRPC.getFileByUUID(downloadRequest)
        } catch (ex: Exception) {

            LOG.error("Error FileGRPCClient.downloadFile: ${ex.localizedMessage}")
            throw SmartInternalErrorException(
                ex.localizedMessage,
                ex.toCauseInfo()
            )
        }
    }

    fun downloadUserFile(fileUUID: String) : FileResponse {
        LOG.info("FileGRPCClient.downloadUserFile executing fileServiceGRPC.getUserFileByUUID by fileUUID: $fileUUID")
        try {
            val downloadRequest = UuidRequestMsg
                .newBuilder()
                .setUuid(fileUUID)
                .build()

            return fileServiceGRPC.getUserFileByUUID(downloadRequest)
        } catch (ex: Exception) {

            LOG.error("Error FileGRPCClient.downloadUserFile: ${ex.localizedMessage}")
            throw SmartInternalErrorException(
                ex.localizedMessage,
                ex.toCauseInfo()
            )
        }
    }

    fun deleteUserFile(fileUUID: String) {
        LOG.info("FileGRPCClient.deleteUserFile executing fileServiceGRPC.deleteUserFileByUUID by fileUUID: $fileUUID")
        try {
            val fileRequest = UuidRequestMsg.newBuilder()
                .setUuid(fileUUID)
                .build()

            fileServiceGRPC.deleteUserFileByUUID(fileRequest)
        } catch (ex: Exception) {
            LOG.error("Error FileGRPCClient.deleteUserFile: ${ex.localizedMessage}")
            throw SmartInternalErrorException(
                ex.localizedMessage,
                ex.toCauseInfo()
            )
        }
    }

    fun uploadClientFileStream(
        request: FilesUploadStreamGrpcApiRequest
    ): CompletableFuture<FileUploadProcessResponse> {
        LOG.info("FileGRPCClient.uploadClientFileStream executing for processUUID=${request.processUUID} and clientUUID=${request.clientUUID}")
        val chunkSize = 6 * 1024 * 1024
        val stub = FileServiceGrpc.newStub(grpcChannel)
        val responseFuture = CompletableFuture<FileUploadProcessResponse>()
        val streamObserver = streamObserver(responseFuture)
        val responseObserver = stub.uploadClientFileStream(streamObserver)

        try {
            request.files.forEach { fileRequest ->
                LOG.info("Start processing with processUUID=${request.processUUID} upload file for fileUUID=${fileRequest.fileUUID}, filename=${fileRequest.originalFilename}")
                fileRequest.fileInputStream.use { inputStream ->
                    val totalBytes = fileRequest.fileTotalBytes
                    val totalChunks = (totalBytes + chunkSize - 1) / chunkSize
                    val buffer = ByteArray(chunkSize)

                    (0 until totalChunks).forEach { index ->
                        LOG.info("Upload chunk for processUUID=${request.processUUID} with fileUUID=${fileRequest.fileUUID}, totalChunks: $totalChunks, chunkNumber: $index")
                        val bytesRead = inputStream.read(buffer)
                        val chunk = if (bytesRead < chunkSize) { buffer.copyOf(bytesRead) } else { buffer }

                        val grpcRequest = FilesUploadStream.newBuilder()
                            .setProgressUUID(request.processUUID)
                            .setClientUUID(request.clientUUID)
                            .setUserUuid(request.userUUID)
                            .setTotalBytes(request.totalBytes)
                            .setFileChunk(
                                FileUploadChunk.newBuilder()
                                    .setFileUuid(fileRequest.fileUUID)
                                    .setFilename(fileRequest.originalFilename)
                                    .setFileMediaType(fileRequest.contentType)
                                    .setChunkIndex(index.toInt())
                                    .setTotalChunks(totalChunks.toInt())
                                    .setChunk(ByteString.copyFrom(chunk))
                                    .build()
                            )
                            .build()

                        responseObserver.onNext(grpcRequest)
                    }

                    LOG.info("Send all chunks for processUUID=${request.processUUID} of file with fileUUID: ${fileRequest.fileUUID}")
                }
            }
            responseObserver.onCompleted()
        } catch (ex: Exception) {
            responseFuture.completeExceptionally(ex)
        }

        return responseFuture.exceptionally { ex ->
            LOG.error("Error occurred during file upload for processUUID=${request.processUUID}: ${ex.message}", ex)
            throw SmartInternalErrorException(ex.localizedMessage, ex.toCauseInfo())
        }
    }

    fun getUploadStatus(processUUID: String) : FileUploadProgressApiModel {
        LOG.info("FileGRPCClient.getUploadStatus executing for processUUID=$processUUID")
        val request = UuidRequestMsg
            .newBuilder()
            .setUuid(processUUID)
            .build()

        val response = fileServiceGRPC.getFileUploadStatus(request)
        LOG.info("FileGRPCClient.getUploadStatus executed for processUUID=$processUUID with response: $response")
        return FileUploadProgressApiModel(
            processUUID =  response.progressUUID,
            status = response.status,
            progress = response.progress,
            message = response.message
        )
    }
    
    fun startUploadProcess(request: FilesUploadStreamGrpcApiRequest) {
        LOG.info("FileGRPCClient.startUploadProcess executing for request: $request")
        val request = StartUploadProgressRequest.newBuilder()
            .setProgressUUID(request.processUUID)
            .setClientUUID(request.clientUUID)
            .setUserUuid(request.userUUID)
            .setTotalBytes(request.totalBytes)
            .build()

        fileServiceGRPC.startUploadProgress(request)
    }

    private fun <T> streamObserver(
        responseFuture: CompletableFuture<T>? = null
    ) : StreamObserver<T> {
        val streamObserver = object : StreamObserver<T> {
            override fun onNext(value: T?) {
                responseFuture?.complete(value)
            }

            override fun onError(t: Throwable) {
                responseFuture?.completeExceptionally(t)
            }

            override fun onCompleted() {}
        }

        return streamObserver
    }
}
