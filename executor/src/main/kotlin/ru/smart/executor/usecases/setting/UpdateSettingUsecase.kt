package ru.smart.executor.usecases.setting

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartSetting
import ru.smart.executor.dataproviders.postgres.repository.SettingRepository
import ru.smart.executor.entities.request.setting.UpdateSettingRequest
import ru.smart.executor.usecases.access.CheckSettingAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID

@Service
class UpdateSettingUsecase(
    private val settingRepository: SettingRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val translationService: TranslationService,
    private val checkSettingAccessUsecase: CheckSettingAccessUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: UpdateSettingRequest) : SmartSetting {
        logger.info("UpdateSettingUsecase executing for request: $request")

        val user = getUserFromContextUsecase.execute()

        val setting = settingRepository
            .findBySettingUUIDAndDashboardDeletedFalse(UUID.fromString(request.settingUUID))
            .orElseThrow { SmartNotFoundException(
                translationService.translate(
                    "validation.setting.not.found.by.uuid", request.settingUUID
                )
            )}

        checkSettingAccessUsecase.execute(setting.settingUUID, user)

        setting.settingName = request.settingName
        setting.settingValue = request.settingValue
        setting.updatedBy = user.userName

        return settingRepository.save(setting)
    }
}