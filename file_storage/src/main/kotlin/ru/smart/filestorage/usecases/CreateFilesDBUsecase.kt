package ru.smart.filestorage.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.filestorage.dataproviders.postgres.entities.FileS3
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository

@Service
class CreateFilesDBUsecase(
    private val fileRepository: FileS3Repository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    protected fun execute(files: List<FileS3>) {
        logger.info("CreateFilesDBUsecase executing for files list: $files")
        try {
            fileRepository.saveAll(files)
        } catch (e: Exception) {
            logger.warn("Error while executing CreateFilesDBUsecase with message: ${e.message}")
        }
    }

}