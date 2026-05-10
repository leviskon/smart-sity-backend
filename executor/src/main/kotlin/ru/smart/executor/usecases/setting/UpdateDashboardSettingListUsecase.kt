package ru.smart.executor.usecases.setting

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartSetting
import ru.smart.executor.dataproviders.postgres.repository.SettingRepository
import ru.smart.executor.entities.request.setting.UpdatedDashboardSettingApiRequest
import ru.smart.executor.entities.response.setting.SettingDetailsApiModel
import ru.smart.executor.usecases.access.CheckDashboardAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toSettingDetailsApiModel
import java.util.*

@Service
class UpdateDashboardSettingListUsecase(
    private val settingRepository: SettingRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkDashboardAccessUsecase: CheckDashboardAccessUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(
        request: List<UpdatedDashboardSettingApiRequest>,
        dashboardUUID: String
    ) : List<SettingDetailsApiModel> {
        logger.info("UpdateDashboardSettingListUsecase executing for request: $request")

        val user = getUserFromContextUsecase.execute()
        val dashboardUUIDFromString = UUID.fromString(dashboardUUID)

        checkDashboardAccessUsecase.execute(dashboardUUIDFromString, user)

        val settingsMap = settingRepository
            .findAllByDashboardUUIDAndDashboardDeletedFalse(dashboardUUIDFromString)
            .associateBy { it.settingUUID }

        if (settingsMap.isEmpty())
            logger.warn("No active settings found for dashboard UUID $dashboardUUID. The dashboard might be deleted or have not settings.")

        val updatedSettings = request.map { updateRequest ->
            val settingId = updateRequest.settingUUID

            val existingSetting = settingsMap[settingId] ?: throw SmartNotFoundException(
                translationService.translate("validation.setting.not.found.by.uuid", settingId)
            )

            existingSetting.settingName = updateRequest.settingName.trim()
            existingSetting.settingValue = updateRequest.settingValue.trim()
            existingSetting.updatedBy = user.userName

            existingSetting
        }

        return settingRepository.saveAll(updatedSettings).map { it.toSettingDetailsApiModel() }
    }
}