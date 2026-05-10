package ru.smart.executor.usecases.setting

import com.google.protobuf.ByteString
import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.BaseMessage
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.common.entities.DashboardSettingTypeEnum
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.executor.dataproviders.grpc.FileGRPCClient
import ru.smart.executor.dataproviders.postgres.entities.SmartSetting
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.dataproviders.postgres.repository.SettingRepository
import ru.smart.executor.entities.response.setting.SettingDetailsApiModel
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toSettingDetailsApiModel
import java.util.UUID
import javax.transaction.Transactional

@Service
class CreatePetrolVideoSettingUsecase(
    private val dashboardRepository: DashboardRepository,
    private val settingRepository: SettingRepository,
    private val translationService: TranslationService,
    private val fileGRPCClient: FileGRPCClient,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(dashboardUUID: UUID, uploadFile: MultipartFile) : SettingDetailsApiModel {
        logger.info("CreateScreensaverSettingUsecase executing for dashboard with UUID: $dashboardUUID")

        val user = getUserFromContextUsecase.execute()

        dashboardRepository
            .findByDashboardUUIDAndDashboardDeletedFalse(dashboardUUID)
            .orElseThrow {SmartNotFoundException(translationService.translate("validation.dashboard.not.found.by.uuid", dashboardUUID))
            }.apply {
                if (!DashboardTypeEnum.getScreensaverVideoDashboardTypes().contains(dashboardType))
                    throw SmartBadRequestException(translationService.translate("validation.dashboard.invalid.type"))
            }

        if (settingRepository.existsByDashboardUUIDAndSettingType(dashboardUUID, DashboardSettingTypeEnum.PETROL_STATION_VIDEO)) {
            val validateMessageList = ArrayList<BaseMessage>()

            validateMessageList.add(
                FieldValidationMessage(
                    ApiErrorType.VALIDATION,
                    translationService.translate("validation.setting.petrol.station.video.exist"),
                    "uploadFile"))

            throw ValidationFieldException(translationService.translate("validation.create.setting"), validateMessageList)
        }

        val screensaverFileUUID = fileGRPCClient.uploadFile(
            fileUUID = UUID.randomUUID().toString(),
            userUUID = user.userUUID.toString(),
            userFileName = uploadFile.originalFilename.toString(),
            userFileContent = ByteString.copyFrom(uploadFile.bytes),
            fileMediaType = uploadFile.contentType.toString()
        )

        val newPetrolVideoSetting = SmartSetting(
            dashboardUUID = dashboardUUID,
            settingType = DashboardSettingTypeEnum.PETROL_STATION_VIDEO,
            settingName = uploadFile.originalFilename.toString(),
            settingValue = screensaverFileUUID.uuid,
            createdBy = user.userName,
            updatedBy = user.userName
        )

        return settingRepository.save(newPetrolVideoSetting).toSettingDetailsApiModel()
    }
}