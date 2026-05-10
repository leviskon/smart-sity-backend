package ru.smart.filestorage.usecases

import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.TranslationService
import ru.smart.common.logger.ServiceCustomLogger
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository
import ru.smart.filestorage.grpc.gen.UuidsRequestMsg
import java.util.*

@Service
class DeleteFilesUsecase(
    private val fileRepository: FileS3Repository
) {

    private val LOG = ServiceCustomLogger.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(request: UuidsRequestMsg) {
        LOG.info("delete DeleteFilesUsecase. request: $request")

        val filesUUIDs = request.filesUuidsList.map { UUID.fromString(it.uuid) }

        val filesS3 = fileRepository.findAllById(filesUUIDs)
        filesS3.forEach{
            it.deleted = true
        }

        fileRepository.saveAll(filesS3)
    }
}