package ru.smart.executor.usecases.group

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartGroup
import ru.smart.executor.dataproviders.postgres.repository.GroupRepository
import java.util.*

@Service
class GetGroupUsecase(
    private val groupRepository: GroupRepository,
    private val translationService: TranslationService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(groupUUID: String) : SmartGroup {
        logger.info("GetGroupUsecase execute by groupUUID: $groupUUID")

        return groupRepository
            .findByGroupUUIDAndGroupDeletedFalse(UUID.fromString(groupUUID))
            .orElseThrow{ SmartNotFoundException(
                translationService.translate("validation.group.not.found.by.uuid", groupUUID)
            )}
    }

}