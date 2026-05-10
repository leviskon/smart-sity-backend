package ru.smart.filestorage.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.grpc.gen.UuidRequestMsg
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository
import ru.smart.filestorage.services.MinioS3Service
import java.util.*

@Service
class DeleteUserFileUsecase(
    private val fileS3Repository: FileS3Repository,
    private val translationService: TranslationService,
    private val s3Service: MinioS3Service,
    @Value(value = "\${s3service.endpoint.user.file}")
    private val userCreateEndpoint: String = "user/file",
) : DeleteFilesDBUsecase(fileS3Repository) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: UuidRequestMsg) {
        logger.info("DeleteUserFileUsecase executing delete user file by fileUUID: ${request.uuid}")

        val userFileFromDb = fileS3Repository
            .findByFileUUIDAndDeletedFalse(UUID.fromString(request.uuid))
            .orElseThrow {
                SmartNotFoundException(
                    translationService.translate("validation.file.not.found.by.uuid", request.uuid)
                )
            }

        val filePath = "${userFileFromDb.createdBy}/$userCreateEndpoint/${userFileFromDb.filePath}"
        s3Service.deleteFileFromS3(filePath)
        execute(listOf(userFileFromDb))
        logger.info("DeleteUserFileUsecase successfully deleted user file with fileUUID: ${request.uuid}")
    }
}