package ru.smart.filestorage.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository
import ru.smart.filestorage.grpc.gen.FileResponse
import ru.smart.filestorage.grpc.gen.FileUploadRequest
import ru.smart.filestorage.services.MinioS3Service
import ru.smart.filestorage.util.toFileApiModel
import ru.smart.filestorage.util.toFileS3

@Service
class CreateFileUsecase(
    fileS3Repository: FileS3Repository,
    private val s3Service: MinioS3Service,
    @Value(value = "\${s3service.endpoint.common.file}")
    private val commonCreateEndpoint: String = "common/files"
) : CreateFileDBUseCase(fileS3Repository) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: FileUploadRequest, createEndpoint: String = commonCreateEndpoint) : FileResponse {
        logger.info("CreateFileUsecase executing and save file in file storage")

        val fileApiModel = request.toFileApiModel(createEndpoint)

        s3Service.uploadFileToS3(
            filePath = fileApiModel.filePath,
            fileKey = fileApiModel.fileKey,
            fileContent = fileApiModel.fileContent,
        )

        execute(request.toFileS3(fileApiModel.fileKey))

        return FileResponse
            .newBuilder()
            .setUuid(request.fileUuid)
            .build()
    }

}