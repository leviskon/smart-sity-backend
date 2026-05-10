package ru.smart.executor.usecases.access

import org.springframework.stereotype.Service
import ru.smart.common.SmartForbiddenException
import ru.smart.common.TranslationService
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartUser
import java.util.UUID

@Service
class CheckContentAccessUsecase(
    private val translationService: TranslationService
) {

    fun execute(user: SmartUser, dashboardClientUUID: UUID) {
        if (user.groupName != UserGroupEnum.ADMIN && (user.clientUUID == null || dashboardClientUUID != user.clientUUID)) {
            throw SmartForbiddenException(
                translationService.translate("error.auth.forbidden.content.access")
            )
        }
    }
}