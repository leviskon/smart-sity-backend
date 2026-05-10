package ru.smart.executor.usecases.schedule

import org.apache.logging.log4j.LogManager
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.executor.dataproviders.postgres.repository.ScheduleModeRepository
import ru.smart.executor.dataproviders.postgres.repository.ScheduleRepository
import ru.smart.executor.dataproviders.postgres.spec.schedule.ScheduleSpec
import ru.smart.executor.entities.request.schedule.DeleteSchedulesRequest
import ru.smart.executor.events.DeleteScheduleEvent

@Service
class DeleteSchedulesUsecase(
    private val scheduleRepository: ScheduleRepository,
    private val translationService: TranslationService,
    private val scheduleModeRepository: ScheduleModeRepository,
    private val applicationEventPublisher: ApplicationEventPublisher
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: DeleteSchedulesRequest) {
        logger.info("DeleteSchedulesUsecase start executing for request: $request")
        val scheduleUUIDs = request.scheduleUUIDs.map { it.toUUID() }.toSet()
        val scheduleSpec = Specification.where(ScheduleSpec.hasUUIDs(scheduleUUIDs))
        val schedules = scheduleRepository.findAll(scheduleSpec)
        val existingScheduleUUIDs = schedules.map { it.scheduleUUID }.toSet()
        val notFoundUUIDs = scheduleUUIDs - existingScheduleUUIDs

        if (notFoundUUIDs.isNotEmpty()) {
            logger.warn("DeleteSchedulesUsecase: some schedules not found: $notFoundUUIDs")
            throw SmartNotFoundException(translationService.translate("validation.schedule.not.found.by.uuids", notFoundUUIDs.joinToString(", ")))
        }

        if (existingScheduleUUIDs.isNotEmpty()) {
            scheduleModeRepository.deleteByScheduleUUIDs(existingScheduleUUIDs)
            scheduleRepository.deleteAllInBatch(schedules)
            val event = DeleteScheduleEvent(this, existingScheduleUUIDs)
            applicationEventPublisher.publishEvent(event)
        }

        logger.info("DeleteSchedulesUsecase successfully executed for request: $request")
    }
}