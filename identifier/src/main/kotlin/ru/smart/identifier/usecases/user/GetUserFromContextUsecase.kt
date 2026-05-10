package ru.smart.identifier.usecases.user

import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.SmartUnauthorizedException
import ru.smart.common.TranslationService
import ru.smart.identifier.dataproviders.postgres.entities.SmartUser
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.jwt.authentication.UserAuthModel
import java.util.*

/**
 * Получение пользователя из контекста
 *
 * @date 12.02.2023
 * @author Savoskin
 */
@Service
class GetUserFromContextUsecase(
    private val userRepository: UserRepository,
    private val translationService: TranslationService
) {

    fun execute(): SmartUser {

        val userPrincipal = SecurityContextHolder.getContext().authentication.principal
        val userAuthModel = if (userPrincipal is UserAuthModel) {
            userPrincipal
        } else {
            throw SmartUnauthorizedException(translationService.translate("error.auth.refreshtoken.getting"))
        }

        val user = userRepository.findById(UUID.fromString(userAuthModel.userUUID)).orElseThrow {
            SmartNotFoundException(translationService.translate("validation.user.not.found.by.uuid", userAuthModel.userUUID))
        }

        if (user.userDeleted || user.userBlocked) {
            throw SmartUnauthorizedException(translationService.translate("error.auth.invalid.credentials",
                translationService.translate("error.auth.invalid.credentials.detailed")))
        }

        return user
    }

}
