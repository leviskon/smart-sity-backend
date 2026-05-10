package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.api.error.ApiErrorType
import ru.smart.common.api.error.BaseMessage
import ru.smart.common.api.error.FieldValidationMessage
import ru.smart.common.api.error.ValidationFieldException
import ru.smart.common.identity.UserGroupEnum
import ru.smart.executor.domain.dashboard.entities.SmartDashboard
import ru.smart.executor.dataproviders.postgres.entities.SmartUser
import ru.smart.executor.dataproviders.postgres.repository.ClientRepository
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.dataproviders.postgres.repository.UserRepository
import ru.smart.executor.entities.request.dashboard.CreateDashboardApiRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.*
import javax.transaction.Transactional
import kotlin.collections.ArrayList

@Service
class CreateDashboardUsecase(
    private val dashboardRepository: DashboardRepository,
    private val userRepository: UserRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val passwordEncoder: PasswordEncoder,
    private val clientRepository: ClientRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(
        request: CreateDashboardApiRequest,
        dashboardDeleted: Boolean
    ) : SmartDashboard {

        logger.info("CreateDashboardUsecase executing for request: $request")
        val user = getUserFromContextUsecase.execute()
        val dashboardCode = request.dashboardCode.trim()

        dashboardRepository
            .findByDashboardCodeAndDashboardDeletedFalse(dashboardCode)
            .ifPresent {
                val validateMessageList = ArrayList<BaseMessage>()

                validateMessageList.add(
                    FieldValidationMessage(
                        ApiErrorType.VALIDATION,
                        translationService
                            .translate("validation.dashboard.existing.by.code"),
                        "dashboardCode"
                    )
                )

                throw ValidationFieldException(
                    translationService.translate("validation.create.dashboard"),
                    validateMessageList
                )
            }

        val client = clientRepository
            .findByClientUUIDAndClientDeletedFalse(request.clientUUID)
            .orElseThrow {
                SmartNotFoundException(
                    translationService.translate("validation.client.not.found.by.uuid", request.clientUUID),
                )
            }

        val dashboardUser = SmartUser(
            userName = UUID.randomUUID().toString(),
            groupName = UserGroupEnum.DASHBOARD,
            userEmail = dashboardCode,
            password = passwordEncoder.encode(request.dashboardPassword),
            clientUUID = client.clientUUID,
            fullName = null,
            userPhone = null,
            userPayload = "{\"about\":\"\",\"gender\":\"UNKNOWN\"}",
            commentOnChange = "created by ${user.userName}",
            createdBy = user.userName,
            updatedBy = user.userName
        )

        val createdDashboardUser = userRepository.save(dashboardUser)

        val dashboard = SmartDashboard(
            userUUID = user.userUUID,
            dashboardUserUUID = createdDashboardUser.userUUID,
            dashboardWidth = 0,
            dashboardHeight = 0,
            dashboardCode = dashboardCode,
            dashboardName = request.dashboardName.trim(),
            dashboardPayload = request.dashboardPayload?.trim()?.ifEmpty { null },
            dashboardType = request.dashboardType,
            dashboardDeleted = dashboardDeleted,
            createdBy = user.userName,
            updatedBy = user.userName,
        )

        return dashboardRepository.save(dashboard)
    }

}