package ru.smart.executor.usecases.schedule

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartBadRequestException
import ru.smart.common.SmartNotFoundException
import ru.smart.common.Timezones
import ru.smart.common.TranslationService
import ru.smart.common.api.utils.toLocalTime
import ru.smart.common.api.utils.toTimestampWithoutZone
import ru.smart.executor.dataproviders.postgres.entities.SmartScheduleMode
import ru.smart.executor.dataproviders.postgres.repository.ScheduleModeRepository
import ru.smart.executor.dataproviders.postgres.repository.ScheduleRepository
import ru.smart.executor.dataproviders.postgres.spec.schedule.ScheduleModeSpec
import ru.smart.executor.domain.common.spec.SpecBuilder
import ru.smart.executor.entities.request.schedule.CreateScheduleModeRequest
import ru.smart.executor.entities.response.schedule.ScheduleModeApiModel
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toScheduleMode
import ru.smart.executor.util.convert.toScheduleModeApiModel
import ru.smart.executor.util.validation.RequestValidator
import java.util.UUID

@Service
class CreateScheduleModeUsecase(
    private val scheduleRepository: ScheduleRepository,
    private val scheduleModeRepository: ScheduleModeRepository,
    private val translationService: TranslationService,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val requestValidator: RequestValidator,
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(scheduleUUID: UUID, request: CreateScheduleModeRequest) : ScheduleModeApiModel {
        logger.info("CreateScheduleModeUsecase start executing for scheduleUUID: $scheduleUUID with request: $request")
        val user = getUserFromContextUsecase.execute()
        requestValidator.validate(request)

        val schedule = scheduleRepository.findById(scheduleUUID)
            .orElseThrow { SmartNotFoundException(translationService.translate("validation.schedule.not.found")) }

        validateNoOverlap(schedule.scheduleUUID, request)

        val scheduleMode = request.toScheduleMode(schedule.scheduleUUID, user.userName).markNew()
        schedule.updatedBy = user.userName
        schedule.updated = DateTime.now(Timezones.system).toTimestampWithoutZone()
        scheduleModeRepository.saveAndFlush(scheduleMode)
        val response = scheduleMode.toScheduleModeApiModel()
        logger.info("CreateScheduleModeUsecase successfully executed for request: $request with response: $response")
        return response
    }

    private fun validateNoOverlap(scheduleUUID: UUID, request: CreateScheduleModeRequest) {
        val newStart = request.startTime.toLocalTime()
        val newEnd = request.endTime.toLocalTime()

        val spec = SpecBuilder
            .init<SmartScheduleMode>()
            .and(ScheduleModeSpec.hasScheduleUUID(scheduleUUID))
            .build()

        val existingModes = scheduleModeRepository.findAll(spec)
        val overlappedModes = existingModes.filter { mode ->
            val existingStart = mode.startTime
            val existingEnd = mode.endTime

            newStart < existingEnd && newEnd > existingStart
        }

        if (overlappedModes.isNotEmpty()) {
            val overlapsDescription = overlappedModes.joinToString(", ") { mode ->
                "${mode.startTime} - ${mode.endTime}"
            }

            val rangeDescription = "${request.startTime} - ${request.endTime}"

            throw SmartBadRequestException(
                translationService.translate(
                    "validation.schedule.mode.time.overlap",
                    rangeDescription,
                    overlapsDescription
                )
            )
        }
    }
}