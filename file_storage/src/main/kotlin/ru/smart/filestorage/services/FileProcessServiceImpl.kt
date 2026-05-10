package ru.smart.filestorage.services

import com.google.protobuf.ByteString
import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartInternalErrorException
import ru.smart.common.rpc.toCauseInfo
import ru.smart.common.entities.FileProcessMessageEnum
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository
import ru.smart.filestorage.entities.FileChunkApiModel
import ru.smart.filestorage.entities.FileUploadProcessApiModel
import ru.smart.common.grpc.gen.FileUploadStatus
import ru.smart.filestorage.usecases.CreateFileDBUseCase
import ru.smart.filestorage.util.LimitedSizeConcurrentHashMap
import ru.smart.filestorage.util.toFileS3

@Service
class FileProcessServiceImpl(
    fileRepository: FileS3Repository,
    private val minioS3Service: MinioS3Service,
) : CreateFileDBUseCase(fileRepository), FileProcessService<String, FileUploadProcessApiModel> {

    private val limitedSizeConcurrentHashMap =
        LimitedSizeConcurrentHashMap<String, FileUploadProcessApiModel>(100)

    private val logger = LogManager.getLogger(this::class.java)

    override fun getFileUploadProgress(progressUUID: String) : FileUploadProcessApiModel? {
        logger.debug("Fetching upload progress for processUUID: $progressUUID")
        return limitedSizeConcurrentHashMap.get(progressUUID)
    }

    override fun getOrPutUploadProcess(
        processUUID: String,
        userUUID: String,
        clientUUID: String,
        totalBytes: Long,
    ) : FileUploadProcessApiModel {
        logger.info("Initializing upload process for processUUID: $processUUID, clientUUID: $clientUUID, totalBytes: $totalBytes")
        return limitedSizeConcurrentHashMap.getOrPut(processUUID) {
            FileUploadProcessApiModel(
                processUUID = processUUID,
                clientUUID = clientUUID,
                userUUID = userUUID,
                totalBytes = totalBytes,
                receivedBytes = 0,
                progress = 0,
                processStatus = FileUploadStatus.PROCESSING,
                processMessage = FileProcessMessageEnum.PROCESSING,
                fileChunks = mutableMapOf()
            )
        }
    }

    override fun uploadFileChunk(
        filePath: String,
        processUUID: String,
        fileChunk: FileChunkApiModel,
        fileChunkData: ByteString
    ) {
        errorWrapper(processUUID) {
            logger.info("Uploading file chunk for processUUID: $processUUID, file chunk: $fileChunk")
            limitedSizeConcurrentHashMap.get(processUUID)?.apply {
                logger.debug("Uploading chunk for $processUUID, fileUUID: ${fileChunk.fileUUID}")
                minioS3Service.uploadFileChunk(filePath, processUUID, fileChunk, fileChunkData.toByteArray())
                fileChunks.getOrPut(fileChunk.fileUUID) { mutableSetOf() }.add(fileChunk)
                receivedBytes += fileChunk.totalBytes
                val baseProgress = calculateUploadProcess(receivedBytes, totalBytes)
                progress = if (receivedBytes == totalBytes) baseProgress - 10 else baseProgress
                logger.debug("File chunk uploaded progress: processUUID: $processUUID, $progress%, file chunk: $fileChunk")
            }
        }
    }

    override fun mergeFileChunks(
        processUUID: String,
        userUUID: String,
        filePath: String
    ) : FileUploadProcessApiModel? {
        return errorWrapper(processUUID) {
            logger.info("Merging file chunks for processUUID: $processUUID")
            limitedSizeConcurrentHashMap.get(processUUID)?.apply {
                fileChunks.forEach { (fileUUID, fileChunks) ->
                    logger.debug("Saving file from chunks for $processUUID, fileUUID: $fileUUID")

                    if (fileChunks.isNotEmpty()) {
                        minioS3Service.saveFilesFromChunks(processUUID, filePath, fileUUID, fileChunks.toList())
                        execute(fileChunks.first().toFileS3(userUUID))
                        progress = calculateUploadProcess(receivedBytes, totalBytes)
                        fileChunks.clear()
                        logger.debug("Merged chunks processUUID: $processUUID, progress: $progress%, fileUUID: $fileUUID")
                    }
                }

                if (processStatus == FileUploadStatus.ERROR) return@apply

                processStatus = FileUploadStatus.COMPLETED
                processMessage = FileProcessMessageEnum.COMPLETED
                logger.info("File upload completed for processUUID: $processUUID with progress: 100%")
            }
        }
    }

    override fun uploadFileChunkAsFile(
        processUUID: String,
        userUUID: String,
        filePath: String,
        fileChunk: FileChunkApiModel,
        fileChunkData: ByteString,
    ) {
        errorWrapper(processUUID) {
            logger.info("Uploading chunk as a file for processUUID: $processUUID, file chunk: $fileChunk")
            limitedSizeConcurrentHashMap.get(processUUID)?.apply {
                val fileKey = "${fileChunk.fileUUID}.${fileChunk.fileName.substringAfterLast(".")}"
                logger.debug("Uploading file to S3 with key: $fileKey")
                minioS3Service.uploadFileToS3(fileChunkData.toByteArray(), filePath, fileKey)
                fileChunks.getOrPut(fileChunk.fileUUID) { mutableSetOf() }
                execute(fileChunk.toFileS3(userUUID))
                receivedBytes += fileChunk.totalBytes
                progress = calculateUploadProcess(receivedBytes, totalBytes)
                logger.debug("Uploaded file chunk as file processUUID: $processUUID, progress: $progress%, file chunk: $fileChunk")
            }
        }
    }

    fun setProcessError(processUUID: String) {
        logger.warn("Setting process error for processUUID: $processUUID")
        limitedSizeConcurrentHashMap.get(processUUID)?.apply {
            processStatus = FileUploadStatus.ERROR
            processMessage = FileProcessMessageEnum.ERROR
            fileChunks.clear()
            logger.error("ProcessUUID: $processUUID marked as ERROR")
        }
    }

    private fun calculateUploadProcess(receivedBytes: Long, totalBytes: Long) : Int =
        (receivedBytes * 100 / totalBytes).toInt()

    private fun<T> errorWrapper(
        processUUID: String, action: () -> T
    ) : T {
        try {
            return action()
        } catch (e: Exception) {
            logger.error("Error occurred during processing processUUID: $processUUID", e)
            setProcessError(processUUID)
            throw SmartInternalErrorException(e.localizedMessage, e.toCauseInfo())
        }
    }
}

