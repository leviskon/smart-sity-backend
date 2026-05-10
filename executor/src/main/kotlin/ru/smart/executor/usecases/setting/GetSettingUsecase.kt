package ru.smart.executor.usecases.setting

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartSetting
import ru.smart.executor.dataproviders.postgres.repository.SettingRepository
import ru.smart.executor.usecases.access.CheckSettingAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID

@Service
class GetSettingUsecase(
    private val settingRepository: SettingRepository,
    private val translationService: TranslationService,
    private val checkSettingAccessUsecase: CheckSettingAccessUsecase,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(settingUUID: String) : SmartSetting {
        logger.info("GetSettingUsecase executing by composite key: $settingUUID")
        val user = getUserFromContextUsecase.execute()

        val setting = settingRepository
            .findBySettingUUIDAndDashboardDeletedFalse(UUID.fromString(settingUUID))
            .orElseThrow{ SmartNotFoundException(
                translationService.translate(
                    "validation.setting.not.found.by.uuid", settingUUID
                )
            )}

        checkSettingAccessUsecase.execute(setting.settingUUID, user)

        return setting
    }
}