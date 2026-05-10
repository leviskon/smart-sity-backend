package ru.smart.executor.usecases.setting

import com.google.protobuf.ByteString
import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.grpc.FileGRPCClient
import ru.smart.executor.dataproviders.postgres.repository.SettingRepository
import ru.smart.executor.entities.response.setting.SettingDetailsApiModel
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toSettingDetailsApiModel
import java.util.UUID

@Service
class UpdatePetrolVideoSettingUsecase(
    private val settingRepository: SettingRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val translationService: TranslationService,
    private val fileGRPCClient: FileGRPCClient,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(settingUUID: UUID, uploadFile: MultipartFile) : SettingDetailsApiModel {
        logger.info("UpdatePetrolStationSettingUsecase executing by settingUUID: $settingUUID")

        val user = getUserFromContextUsecase.execute()

        val setting = settingRepository
            .findBySettingUUIDAndDashboardDeletedFalse(settingUUID)
            .orElseThrow {
                throw SmartNotFoundException(translationService.translate("validation.setting.not.found.by.uuid", settingUUID))
            }

        val screensaverFileUUID = fileGRPCClient.updateFile(
            fileUUID = setting.settingValue,
            userUUID = user.userUUID.toString(),
            userFileName = uploadFile.originalFilename.toString(),
            userFileContent = ByteString.copyFrom(uploadFile.bytes),
            fileMediaType = uploadFile.contentType.toString()
        )

        setting.settingName = uploadFile.originalFilename.toString()
        setting.settingValue = screensaverFileUUID.uuid
        setting.updatedBy = user.userName

        settingRepository.save(setting)
        return setting.toSettingDetailsApiModel()
    }

}