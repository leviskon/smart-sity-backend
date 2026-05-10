package ru.smart.executor.usecases.user

import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.permission.PermissionsClient
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.UserRepository
import ru.smart.executor.entities.response.user.UserApiModel
import ru.smart.executor.util.convert.toApiModel
import java.util.*

/**
 * Получение пользователя
 *
 * @date 22.06.2022
 * @author Savoskin
 */
@Service
class GetUserUsecase(
    private val userRepository: UserRepository,
    private val translationService: TranslationService,
    private val permissionsClient: PermissionsClient
) {

    fun execute(userUUID: String): UserApiModel {

        val user = userRepository.findById(UUID.fromString(userUUID)).orElseThrow {
            SmartNotFoundException(translationService.translate("validation.user.not.found.by.uuid", userUUID))
        }
//        permissionsClient.assertPermissions(
//            entity = "USER",
//            action = "READ",
//            abacPermissionObject = user.toPermissionObject()
//        )

        return user.toApiModel()
    }

}
