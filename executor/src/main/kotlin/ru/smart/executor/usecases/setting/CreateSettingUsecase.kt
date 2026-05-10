package ru.smart.executor.usecases.setting

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.BaseMessage
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.executor.dataproviders.postgres.entities.SmartSetting
import ru.smart.executor.dataproviders.postgres.repository.SettingRepository
import ru.smart.executor.entities.request.setting.CreateSettingApiRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID

@Service
class CreateSettingUsecase(
    private val settingRepository: SettingRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val translationService: TranslationService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: CreateSettingApiRequest) : SmartSetting {
        logger.info("CreateSettingUsecase executing for request: $request")

        val user = getUserFromContextUsecase.execute()
        val dashboardId = UUID.fromString(request.dashboardUUID)

        if (settingRepository.existsByDashboardUUIDAndSettingType(dashboardId, request.settingType)) {
            val validateMessageList = ArrayList<BaseMessage>()

            FieldValidationMessage(
                ApiErrorType.VALIDATION,
                translationService.translate("validation.setting.already.exist.by.type", request.settingType),
                "settingType"
            )

            throw ValidationFieldException(translationService.translate("validation.create.setting"), validateMessageList)
        }

        val setting = SmartSetting(
            dashboardUUID = dashboardId,
            settingType = request.settingType,
            settingName = request.settingName,
            settingValue = request.settingValue,
            createdBy = user.userName,
            updatedBy = user.userName,
        )

        return settingRepository.save(setting)
    }

}