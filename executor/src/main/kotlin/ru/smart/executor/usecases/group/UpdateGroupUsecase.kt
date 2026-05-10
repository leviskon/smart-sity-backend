package ru.smart.executor.usecases.group

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.ExceptionFieldValidationDetail
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartValidationException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartGroup
import ru.smart.executor.dataproviders.postgres.repository.GroupRepository
import ru.smart.executor.entities.request.group.UpdateGroupApiRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import javax.transaction.Transactional

@Service
class UpdateGroupUsecase(
    private val groupRepository: GroupRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: UpdateGroupApiRequest) : SmartGroup {
        logger.info("UpdateContentGroupUsecase executing for request: $request")
        val user = getUserFromContextUsecase.execute()

        groupRepository
            .existsByGroupNameIgnoreCaseAndGroupUUIDNotAndGroupDeletedFalse(
                groupName = request.groupName,
                groupUUID = request.groupUUID
            ).takeIf { it }
            ?.also { throw SmartValidationException(
                translationService.translate("validation.update.group"),
                listOf(ExceptionFieldValidationDetail(
                    "groupName",
                    translationService.translate("validation.group.by.name.exist", request.groupName))
                )
            )}

        val group = groupRepository
            .findByGroupUUIDAndGroupDeletedFalse(request.groupUUID)
            .orElseThrow{ SmartNotFoundException(
                translationService.translate("validation.group.not.found.by.uuid", request.groupUUID)
            )}

        group.groupName = request.groupName
        group.groupDescription = request.groupDescription
        group.updatedBy = user.userName
        groupRepository.save(group)
        return group
    }

}