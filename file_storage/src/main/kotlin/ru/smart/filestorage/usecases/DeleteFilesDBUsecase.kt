package ru.smart.filestorage.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.filestorage.dataproviders.postgres.entities.FileS3
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository

@Service
class DeleteFilesDBUsecase(
    private val fileRepository: FileS3Repository
) {

    private val logger = LogManager.getLogger(this::class.java)

    protected fun execute(files: List<FileS3>) {
        logger.info("DeleteFilesDBUsecase executing for files: $files")
        try {
            fileRepository.deleteAll(files)
            logger.info("DeleteFilesDBUsecase executed for files: $files")
        } catch (e: Exception) {
            logger.warn("Error while executing DeleteFilesDBUsecase with message: ${e.message}")
        }
    }

}