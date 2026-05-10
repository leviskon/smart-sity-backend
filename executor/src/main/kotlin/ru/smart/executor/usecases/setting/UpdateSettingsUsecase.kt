package ru.smart.executor.usecases.setting

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartSetting
import ru.smart.executor.dataproviders.postgres.repository.SettingRepository
import ru.smart.executor.entities.request.setting.UpdateSettingRequest
import ru.smart.executor.usecases.access.CheckDashboardAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.*

@Service
class UpdateSettingsUsecase(
    private val settingRepository: SettingRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkDashboardAccessUsecase: CheckDashboardAccessUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(
        request: List<UpdateSettingRequest>,
        dashboardUUID: String
    ) : List<SmartSetting> {
        logger.info("UpdateSettingsUsecase executing for request: $request")

        val user = getUserFromContextUsecase.execute()
        val dashboardUUIDFromString = UUID.fromString(dashboardUUID)

        checkDashboardAccessUsecase.execute(dashboardUUIDFromString, user)

        val settingsMap = settingRepository
            .findAllByDashboardUUIDAndDashboardDeletedFalse(dashboardUUIDFromString)
            .associateBy { it.settingUUID }

        val updatedSettings = request.map { updateRequest ->
            val settingId = UUID.fromString(updateRequest.settingUUID)
            val existingSetting = settingsMap[settingId] ?: throw SmartNotFoundException(
                translationService.translate("validation.setting.not.found.by.uuid", settingId)
            )

            existingSetting.settingName = updateRequest.settingName
            existingSetting.settingValue = updateRequest.settingValue
            existingSetting.updatedBy = user.userName

            existingSetting
        }

        settingRepository.saveAll(updatedSettings)
        return updatedSettings
    }
}
