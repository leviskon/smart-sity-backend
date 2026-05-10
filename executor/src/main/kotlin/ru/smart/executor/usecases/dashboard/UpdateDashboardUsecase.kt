package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.entities.request.dashboard.UpdateDashboardApiRequest
import ru.smart.executor.entities.response.dashboard.DashboardApiModel
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toApiModel
import java.util.UUID

@Service
class UpdateDashboardUsecase(
    private val dashboardRepository: DashboardRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Throws(SmartException::class)
    fun execute(request: UpdateDashboardApiRequest) : DashboardApiModel {
        logger.info("Executing updateDashboardUseCase, request: $request")
        val user = getUserFromContextUsecase.execute()

        val dashboardToUpdate = dashboardRepository
           .findByDashboardUUIDAndDashboardDeletedFalse(UUID.fromString(request.dashboardUUID))
           .orElseThrow {
               SmartNotFoundException(
                   translationService
                       .translate("validation.dashboard.not.found.by.uuid", request.dashboardUUID))
           }

        dashboardToUpdate.dashboardName = request.dashboardName
        dashboardToUpdate.dashboardPayload = request.dashboardPayload
        dashboardToUpdate.updatedBy = user.userName
        return dashboardRepository.save(dashboardToUpdate).toApiModel()
    }

}