package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.entities.DashboardSettingTypeEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartSetting
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.dataproviders.postgres.repository.SettingRepository
import ru.smart.executor.usecases.access.CheckDashboardAccessUsecase
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.*

@Service
class GetDashboardPetrolStationVideoSettingsUsecase(
    private val settingRepository: SettingRepository,
    private val dashboardRepository: DashboardRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val checkDashboardAccessUsecase: CheckDashboardAccessUsecase,
    private val translationService: TranslationService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(dashboardUUID: String) : List<SmartSetting> {
        logger.info("GetDashboardPetrolStationSettingsUsecase executing with dashboardUUID: $dashboardUUID")
        val user = getUserFromContextUsecase.execute()

        val dashboard = dashboardRepository
            .findByDashboardUUIDAndDashboardDeletedFalse(UUID.fromString(dashboardUUID))
            .orElseThrow {
                SmartNotFoundException(
                    translationService.translate("validation.dashboard.not.found.by.uuid", dashboardUUID)
                )
            }

        checkDashboardAccessUsecase.execute(dashboard.dashboardUUID, user)

        return settingRepository.findAllByDashboardUUIDAndSettingTypeIn(
            dashboardUUID = dashboard.dashboardUUID,
            settingTypes = listOf(DashboardSettingTypeEnum.PETROL_STATION_VIDEO)
        )
    }

}