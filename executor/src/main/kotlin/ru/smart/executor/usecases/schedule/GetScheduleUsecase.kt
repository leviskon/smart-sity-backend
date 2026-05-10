package ru.smart.executor.usecases.schedule

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.dataproviders.postgres.repository.ScheduleRepository
import ru.smart.executor.domain.dashboard.interfaces.DashboardRepository
import ru.smart.executor.entities.response.schedule.ScheduleDetailApiModel
import ru.smart.executor.util.convert.toScheduleDetailApiModel
import java.util.UUID

@Service
class GetScheduleUsecase(
    private val scheduleRepository: ScheduleRepository,
    private val dashboardRepository: DashboardRepository,
    private val translationService: TranslationService,
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional(readOnly = true)
    fun execute(scheduleUUID: UUID): ScheduleDetailApiModel {
        logger.info("GetScheduleUsecase start executing for scheduleUUID: $scheduleUUID")

        val scheduleDetailProjection = scheduleRepository
            .findScheduleDetails(scheduleUUID)
            .takeIf { it.isNotEmpty() }
            ?: throw SmartNotFoundException(translationService.translate("validation.schedule.not.found"))

        val dashboardUUIDs = dashboardRepository.findDashboardUUIDsBySchedule(scheduleUUID)
        val response = scheduleDetailProjection.toScheduleDetailApiModel(dashboardUUIDs)
        logger.info("GetScheduleUsecase successfully executed for scheduleUUID: $scheduleUUID with response: $response")
        return response
    }
}