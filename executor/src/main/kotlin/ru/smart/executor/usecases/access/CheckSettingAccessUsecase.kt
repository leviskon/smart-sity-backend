package ru.smart.executor.usecases.access

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartForbiddenException
import ru.smart.common.TranslationService
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartUser
import ru.smart.executor.dataproviders.postgres.repository.SettingRepository
import java.util.*

@Service
class CheckSettingAccessUsecase(
    private val settingRepository: SettingRepository,
    private val translationService: TranslationService
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(settingUUID: UUID, user: SmartUser) {
        logger.info("Checking setting access for user with UUID: ${user.userUUID} and setting UUID: $settingUUID")
        val isUserSetting = settingRepository.isUserSetting(settingUUID, user.clientUUID)

        if (!isUserSetting && user.groupName != UserGroupEnum.ADMIN) {
            throw SmartForbiddenException(
                translationService.translate("error.auth.forbidden.setting.access")
            )
        }
    }
}