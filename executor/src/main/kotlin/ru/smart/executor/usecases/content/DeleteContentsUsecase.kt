package ru.smart.executor.usecases.content

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.usecases.access.CheckContentAccessUsecase
import ru.smart.executor.usecases.file.DeleteClientFilesUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID
import javax.transaction.Transactional

/**
 * @date 06.03.2023
 * @author Savoskin
 */

@Service
class DeleteContentsUsecase(
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val contentRepository: ContentRepository,
    private val translationService: TranslationService,
    private val deleteClientFilesUsecase: DeleteClientFilesUsecase,
    private val checkContentAccessUsecase: CheckContentAccessUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    @Transactional
    fun execute(
        contentUUIDs: Set<UUID>
    ) {
        logger.info("DeleteContentsUsecase executing by contentUUIDs: $contentUUIDs")
        val contents = contentRepository
            .findAllByContentUUIDIsInAndContentDeletedFalse(contentUUIDs)

        (contentUUIDs - contents.map{ it.contentUUID }.toSet())
            .also { notFoundUUIs ->
                if (notFoundUUIs.isNotEmpty()) {
                    throw SmartNotFoundException(
                        translationService.translate(
                            "validation.content.not.found.by.uuid", notFoundUUIs.joinToString(", ")
                        )
                    )
                }
            }

        val fileUUIDs = contents.flatMap { listOf(it.fileUUID, it.coverUUID) }
        val user = getUserFromContextUsecase.execute()

        contents.forEach {
            it.contentDeleted = true
            it.updatedBy = user.userName
            checkContentAccessUsecase.execute(user, it.clientUUID)
        }

        deleteClientFilesUsecase.execute(fileUUIDs)
        contentRepository.saveAll(contents)
    }
}