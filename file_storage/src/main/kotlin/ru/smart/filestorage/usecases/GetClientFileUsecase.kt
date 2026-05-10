package ru.smart.filestorage.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.common.TranslationService
import ru.smart.common.grpc.gen.UuidRequestMsg
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository
import ru.smart.filestorage.grpc.gen.FileResponse
import ru.smart.filestorage.services.MinioS3Service

@Service
class GetClientFileUsecase(
    translationService: TranslationService,
    fileS3Repository: FileS3Repository,
    s3Service: MinioS3Service,
    @Value(value = "\${s3service.endpoint.client.file}")
    private val clientCreateEndpoint: String = "client/files"
) : GetFileByUUIDUsecase(fileS3Repository, translationService, s3Service) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: UuidRequestMsg) : FileResponse {
        logger.info("GetClientFileUsecase executing for request: $request")
        return execute(request, clientCreateEndpoint)
    }

}