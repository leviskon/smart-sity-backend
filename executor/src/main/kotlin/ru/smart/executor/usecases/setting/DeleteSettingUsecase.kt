package ru.smart.executor.usecases.setting

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.SettingRepository
import ru.smart.executor.usecases.access.CheckSettingAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.*

@Service
class DeleteSettingUsecase(
    private val settingRepository : SettingRepository,
    private val translationService: TranslationService,
    private val checkSettingAccessUsecase: CheckSettingAccessUsecase,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(settingUUID: String) {
        logger.info("DeleteSettingUsecase executing with settingUUID: $settingUUID")
        val user = getUserFromContextUsecase.execute()

        val setting = settingRepository
            .findBySettingUUIDAndDashboardDeletedFalse(UUID.fromString(settingUUID))
            .orElseThrow{ SmartNotFoundException(
                translationService.translate(
                    "validation.setting.not.found.by.uuid", settingUUID
                )
            )}

        checkSettingAccessUsecase.execute(setting.settingUUID, user)
        settingRepository.delete(setting)
    }
}
