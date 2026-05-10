package ru.smart.filestorage.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository
import ru.smart.filestorage.grpc.gen.UuidsRequestMsg
import ru.smart.filestorage.services.MinioS3Service
import java.util.*

@Service
class DeleteClientFilesUsecase(
    private val fileS3Repository: FileS3Repository,
    private val translationService: TranslationService,
    private val s3Service: MinioS3Service,
) : DeleteFilesDBUsecase(fileS3Repository) {

    @Value(value = "\${s3service.endpoint.client.file}")
    private val clientCreateEndpoint: String = "client/files"

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(fileUUIDsMsg: UuidsRequestMsg) : UuidsRequestMsg {
        logger.info("DeleteClientFilesUsecase executing for fileUUIDsMsg: $fileUUIDsMsg")
        val fileUUIDs = fileUUIDsMsg.filesUuidsList.map { UUID.fromString(it.uuid) }
        val files = fileS3Repository.findAllByFileUUIDs(fileUUIDs)

        (fileUUIDs - files.map { it.fileUUID }.toSet())
            .also { notFoundUUIDs ->
                if (notFoundUUIDs.isNotEmpty()) {
                    throw SmartNotFoundException(
                        translationService.translate(
                            "validation.file.not.found.by.uuids", notFoundUUIDs.joinToString(", ")
                        )
                    )
                }
            }

        val filePaths = files.map { "${it.createdBy}/$clientCreateEndpoint/${it.filePath}" }
        s3Service.deleteFilesFromS3(filePaths)
        execute(files)
        return fileUUIDsMsg
    }

}