package ru.smart.executor.usecases.group

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.BaseMessage
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.executor.dataproviders.postgres.entities.SmartGroup
import ru.smart.executor.dataproviders.postgres.repository.GroupRepository
import ru.smart.executor.entities.request.group.CreateGroupApiRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import javax.transaction.Transactional

@Service
class CreateGroupUsecase(
    private val groupRepository: GroupRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: CreateGroupApiRequest) : SmartGroup {
        logger.info("CreateContentGroupUsecase executing for request $request")
        val user = getUserFromContextUsecase.execute()

        groupRepository
            .existsByGroupNameIgnoreCaseAndGroupDeletedFalse(request.groupName)
            .takeIf { it }
            ?.also {
                val validateMessageList = ArrayList<BaseMessage>()
                validateMessageList.add(
                    FieldValidationMessage(
                        ApiErrorType.VALIDATION,
                        translationService
                            .translate("validation.group.by.name.exist", request.groupName),
                        "groupName"
                    )
                )
                throw ValidationFieldException(
                    translationService.translate("validation.create.group"),
                    validateMessageList
                )
            }

        val contentGroup = SmartGroup(
            groupName = request.groupName,
            groupDescription = request.groupDescription,
            createdBy = user.userName,
            updatedBy = user.userName
        )

        return groupRepository.save(contentGroup)
    }
}