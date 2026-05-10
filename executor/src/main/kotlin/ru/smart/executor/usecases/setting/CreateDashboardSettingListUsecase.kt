package ru.smart.executor.usecases.setting

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.entities.SmartSetting
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.dataproviders.postgres.repository.SettingRepository
import ru.smart.executor.entities.request.setting.CreateDashboardSettingApiRequest
import ru.smart.executor.entities.response.setting.SettingDetailsApiModel
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toSettingDetailsApiModel
import java.util.*

@Service
class CreateDashboardSettingListUsecase(
    private val settingRepository: SettingRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val dashboardRepository: DashboardRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(
        request: List<CreateDashboardSettingApiRequest>,
        dashboardUUID: String
    ) : List<SettingDetailsApiModel> {
        logger.info("CreateDashboardSettingListUsecase executing for dashboard with UUID: $dashboardUUID and setting request: $request")
        val user = getUserFromContextUsecase.execute()
        val dashboardUUIDFromString = UUID.fromString(dashboardUUID)

        val dashboard = dashboardRepository
            .findByDashboardUUIDAndDashboardDeletedFalse(dashboardUUIDFromString)
            .orElseThrow {
                SmartNotFoundException(
                    translationService.translate("validation.dashboard.not.found.by.uuid", dashboardUUID)
                )
            }

        val settingsMap = settingRepository
            .findAllByDashboardUUID(dashboardUUIDFromString)
            .associateBy { it.settingType }

        val newDashboardSettings = request
            .map { settingRequest ->
                val existingSettingByType = settingsMap[settingRequest.settingType]

                if (existingSettingByType != null) {
                    throw SmartBadRequestException(
                        translationService.translate("validation.setting.already.exist.by.type", existingSettingByType.settingType)
                    )
                }

                SmartSetting(
                    dashboardUUID = dashboard.dashboardUUID,
                    settingType = settingRequest.settingType,
                    settingName = settingRequest.settingName.trim(),
                    settingValue = settingRequest.settingValue.trim(),
                    createdBy = user.userName,
                    updatedBy = user.userName
                )
            }

        return settingRepository.saveAll(newDashboardSettings).map { it.toSettingDetailsApiModel() }
    }
}