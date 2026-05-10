package ru.smart.identifier.usecases.user

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.identity.UserGroupEnum
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import java.util.*

//TODO check permission
/**
 * @date 22.06.2022
 * @author Savoskin
 */
@Service
class DeleteUserUsecase(
    private val translationService: TranslationService,
    private val userRepository: UserRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {

    private val LOG = LogManager.getLogger(this::class.java)

    fun execute(userUUID: String) {
        LOG.info("Execute DeleteUserUsecase.")
        val initial = getUserFromContextUsecase.execute()

        val user = userRepository.findById(UUID.fromString(userUUID)).orElseThrow {
            SmartNotFoundException(translationService.translate("validation.user.not.found.by.uuid", userUUID))
        }

        if (user.groupName == UserGroupEnum.DASHBOARD) {
            throw SmartBadRequestException(
                translationService.translate("validation.user.dashboard.can.not.delete")
            )
        }

        user.userDeleted = true
        user.updatedBy = initial.userName
        userRepository.save(user)
    }

}
