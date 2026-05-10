package ru.smart.identifier.usecases.user

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.TranslationService
import ru.smart.common.identity.UserGroupEnum
import ru.smart.common.api.entities.EnumApiModel
import ru.smart.common.api.entities.ListApiModel

@Service
class GetUserRolesUsecase(
    private val translationService: TranslationService
) {

    private val logger = LogManager.getLogger(this::class.java)
    private val allowedRoles = listOf(UserGroupEnum.USER, UserGroupEnum.ADMIN, UserGroupEnum.CLIENT)

    fun execute() : ListApiModel<EnumApiModel<UserGroupEnum>> {
        logger.info("GetUserRolesUsecase executing for request")

        val roles = UserGroupEnum.values()
            .filter { it in allowedRoles }
            .map { role ->
                EnumApiModel(
                    key = role,
                    value = translationService.translate(role.dictLocaleCode)
                )
            }

        return ListApiModel(roles)
    }
}