package ru.smart.executor.usecases.group

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.GroupRepository
import java.util.*
import kotlin.jvm.Throws

@Service
class CheckGroupExistsOrThrowUsecase(
    private val groupRepository: GroupRepository,
    private val translationService: TranslationService
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Throws(SmartValidationException::class)
    fun execute(groupUUID: UUID) {
        logger.info("CheckGroupExistsOrThrowUsecase executing by groupUUID: $groupUUID")

        groupRepository
            .existsByGroupUUIDAndGroupDeletedFalse(groupUUID)
            .takeIf { !it }
            ?.also { throw SmartValidationException(
                translationService.translate(
                    "validation.group.not.found.by.uuid", groupUUID),
                listOf(
                    ExceptionFieldValidationDetail(
                        "groupUUID",
                        translationService.translate("validation.group.not.found"))
                )
            )}
    }

}