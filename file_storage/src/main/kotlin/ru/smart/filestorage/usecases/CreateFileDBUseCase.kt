package ru.smart.filestorage.usecases

import org.joda.time.DateTime
import org.springframework.stereotype.Service
import ru.smart.common.Timezones
import ru.smart.common.api.utils.toTimestampWithoutZone
import ru.smart.common.logger.ServiceCustomLogger
import ru.smart.filestorage.dataproviders.postgres.entities.FileS3
import ru.smart.filestorage.dataproviders.postgres.repository.FileS3Repository

@Service
class CreateFileDBUseCase (
    private val fileRepository: FileS3Repository
)  {

    private val LOG = ServiceCustomLogger.getLogger(this::class.java)

    protected fun execute(fileS3: FileS3) {
        fileS3.created = DateTime.now(Timezones.system).toTimestampWithoutZone()
        fileS3.updated = DateTime.now(Timezones.system).toTimestampWithoutZone()
        try {
            fileRepository.save(fileS3)
        } catch (e: Exception) {
            LOG.warn("Error createFileDB: ${e.message}")
        }

    }

}
