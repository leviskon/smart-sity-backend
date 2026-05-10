package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import ru.smart.executor.entities.request.setting.CreateDashboardSettingApiRequest
import ru.smart.executor.entities.request.setting.CreateSettingApiRequest
import ru.smart.executor.entities.request.setting.UpdateSettingRequest
import ru.smart.executor.entities.request.setting.UpdatedDashboardSettingApiRequest
import ru.smart.executor.entities.response.setting.SettingDetailsApiModel
import ru.smart.executor.usecases.setting.*
import ru.smart.executor.util.convert.toSettingDetailsApiModel
import java.util.UUID

@Service
class SettingService(
    private val createSettingUsecase: CreateSettingUsecase,
    private val updateSettingUsecase: UpdateSettingUsecase,
    private val getSettingUsecase: GetSettingUsecase,
    private val deleteSettingUsecase: DeleteSettingUsecase,
    private val updateSettingsUsecase: UpdateSettingsUsecase,
    private val createPetrolVideoSettingUsecase: CreatePetrolVideoSettingUsecase,
    private val updatePetrolVideoSettingUsecase: UpdatePetrolVideoSettingUsecase,
    private val updateDashboardSettingListUsecase: UpdateDashboardSettingListUsecase,
    private val createDashboardSettingListUsecase: CreateDashboardSettingListUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun createSetting(request: CreateSettingApiRequest) : SettingDetailsApiModel {
        logger.info("SettingService executing CreateSettingUsecase for request: $request")
        return createSettingUsecase.execute(request).toSettingDetailsApiModel()
    }

    fun updateSetting(request: UpdateSettingRequest) : SettingDetailsApiModel {
        logger.info("SettingService executing UpdateSettingUsecase for request: $request")
        return updateSettingUsecase.execute(request).toSettingDetailsApiModel()
    }

    fun getSetting(settingUUID: String): SettingDetailsApiModel {
        logger.info("SettingService executing GetSettingUsecase by UUID: $settingUUID")
        return getSettingUsecase.execute(settingUUID).toSettingDetailsApiModel()
    }

    fun deleteSetting(settingUUID: String) {
        logger.info("SettingService executing DeleteSettingUsecase by UUID: $settingUUID")
        deleteSettingUsecase.execute(settingUUID)
    }

    fun updateSettings(settings: List<UpdateSettingRequest>, dashboardUUID: String) : List<SettingDetailsApiModel> {
        logger.info("SettingService executing UpdateSettingsUsecase by UUID: $dashboardUUID")
        return updateSettingsUsecase.execute(settings, dashboardUUID).map { it.toSettingDetailsApiModel() }
    }

    fun updateDashboardSettingList(
        request: List<UpdatedDashboardSettingApiRequest>,
        dashboardUUID: String
    ) : List<SettingDetailsApiModel> {
        logger.info("SettingService.updateDashboardSettingList executing UpdateSettingsUsecase by dashboard UUID: $dashboardUUID and setting list to update: $request")
        return updateDashboardSettingListUsecase.execute(request, dashboardUUID)
    }

    fun createDashboardSettingList(
        request: List<CreateDashboardSettingApiRequest>,
        dashboardUUID: String
    ) : List<SettingDetailsApiModel> {
        logger.info("SettingService.createDashboardSettingList executing CreateDashboardSettingListUsecase by dashboard UUID: $dashboardUUID and setting list to create: $request")
        return createDashboardSettingListUsecase.execute(request, dashboardUUID)
    }

    fun createPetrolVideoSetting(dashboardUUID: UUID, screensaverFile: MultipartFile) : SettingDetailsApiModel {
        logger.info("SettingService.createPetrolVideoSetting executing CreatePetrolVideoSettingUsecase for dashboard with UUID: $dashboardUUID")
        return createPetrolVideoSettingUsecase.execute(dashboardUUID, screensaverFile)
    }

    fun updatePetrolVideoSetting(settingUUID: UUID, uploadFile: MultipartFile) : SettingDetailsApiModel {
        logger.info("SettingService.updatePetrolVideoSetting executing UpdatePetrolVideoSettingUsecase for setting with UUID: $settingUUID")
        return updatePetrolVideoSettingUsecase.execute(settingUUID, uploadFile)
    }

}