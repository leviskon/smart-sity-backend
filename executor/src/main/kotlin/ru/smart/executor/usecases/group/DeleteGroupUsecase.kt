package ru.smart.executor.usecases.group

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.GroupRepository
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.*
import javax.transaction.Transactional

@Service
class DeleteGroupUsecase(
    private val groupRepository: GroupRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(groupUUID: String) {
        logger.info("DeleteGroupUsecase executing by groupUUID: $groupUUID")

        val user = getUserFromContextUsecase.execute()

        val group = groupRepository
            .findByGroupUUIDAndGroupDeletedFalse(UUID.fromString(groupUUID))
            .orElseThrow{ SmartNotFoundException(
                translationService.translate("validation.group.not.found.by.uuid", groupUUID)
            )}

        group.groupDeleted = true
        group.updatedBy = user.userName
        groupRepository.save(group)
    }

}