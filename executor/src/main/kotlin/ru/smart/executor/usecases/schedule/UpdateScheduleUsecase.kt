package ru.smart.executor.usecases.schedule

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.Timezones
import ru.smart.common.TranslationService
import ru.smart.common.api.utils.toTimestampWithoutZone
import ru.smart.executor.dataproviders.postgres.repository.ScheduleRepository
import ru.smart.executor.entities.response.schedule.ScheduleApiModel
import ru.smart.executor.entities.request.schedule.UpdateScheduleRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toScheduleApiModel
import java.util.UUID

@Service
class UpdateScheduleUsecase(
    private val scheduleRepository: ScheduleRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(scheduleUUID: UUID, request: UpdateScheduleRequest) : ScheduleApiModel {
        logger.info("UpdateScheduleUsecase start executing for scheduleUUID: $scheduleUUID with request: $request")
        val user = getUserFromContextUsecase.execute()
        val schedule = scheduleRepository.findById(scheduleUUID)
            .orElseThrow{ SmartNotFoundException(translationService.translate("validation.schedule.not.found")) }
        schedule.scheduleName = request.scheduleName.trim()
        schedule.updatedBy = user.userName
        schedule.updated = DateTime.now(Timezones.system).toTimestampWithoutZone()
        val response = schedule.toScheduleApiModel()
        logger.info("UpdateScheduleUsecase successfully executed for scheduleUUID: $scheduleUUID with response: $response")
        return response
    }
}