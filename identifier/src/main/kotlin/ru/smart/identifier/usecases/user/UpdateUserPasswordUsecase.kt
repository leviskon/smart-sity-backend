package ru.smart.identifier.usecases.user

import org.apache.logging.log4j.LogManager
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.identifier.dataproviders.postgres.repository.UserRepository
import ru.smart.identifier.entities.request.user.UpdateUserPasswordApiRequest
import ru.smart.identifier.entities.response.user.UserApiModel
import ru.smart.identifier.util.toApiModel
import java.util.*

//TODO permission
/**
 * Изменение пароля пользователя
 * @date 22.06.2022
 * @author Savoskin
 */
@Service
class UpdateUserPasswordUsecase(
    private val passwordEncoder: PasswordEncoder,
    private val translationService: TranslationService,
    private val userRepository: UserRepository
) {

    private val LOG = LogManager.getLogger(this::class.java)

    fun execute(userUUID: String, request: UpdateUserPasswordApiRequest): UserApiModel {
        LOG.info("Execute UpdateUserPasswordUsecase. request: $request")

        val user = userRepository.findById(UUID.fromString(userUUID)).orElseThrow {
            SmartNotFoundException(translationService.translate("validation.user.not.found.by.uuid", userUUID))
        }

        user.password = passwordEncoder.encode(request.newPassword)
        userRepository.save(user)
        return user.toApiModel()
    }

}
