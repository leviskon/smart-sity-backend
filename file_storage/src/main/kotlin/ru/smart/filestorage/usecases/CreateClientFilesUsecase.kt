package ru.smart.filestorage.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository
import ru.smart.filestorage.grpc.gen.FilesResponse
import ru.smart.filestorage.grpc.gen.FilesUploadRequest
import ru.smart.filestorage.services.MinioS3Service
import ru.smart.filestorage.util.toFileApiModel
import ru.smart.filestorage.util.toFileS3

@Service
class CreateClientFilesUsecase(
    fileRepository: FileS3Repository,
    private val s3Service: MinioS3Service,
) : CreateFilesDBUsecase(fileRepository) {

    private val logger = LogManager.getLogger(this::class.java)

    @Value(value = "\${s3service.endpoint.client.file}")
    private val clientCreateEndpoint: String = "client/files"

    fun execute(request: FilesUploadRequest) : FilesResponse {
        logger.info("CreateClientFilesUsecase executing for request: $request")
        val contentFile = request.content.toFileApiModel("${request.content.userUuid}/$clientCreateEndpoint")
        val coverFile = request.cover.toFileApiModel("${request.cover.userUuid}/$clientCreateEndpoint")

        s3Service.uploadFilesToS3(listOf(contentFile, coverFile))

        val coverAsFileS3 = request.cover.toFileS3(coverFile.fileKey)
        val contentAsFileS3 = request.content.toFileS3(contentFile.fileKey)

        execute(listOf(coverAsFileS3, contentAsFileS3))

        return FilesResponse
            .newBuilder()
            .setContentUuid(request.content.fileUuid)
            .setCoverUuid(request.cover.fileUuid)
            .build()
    }
}
