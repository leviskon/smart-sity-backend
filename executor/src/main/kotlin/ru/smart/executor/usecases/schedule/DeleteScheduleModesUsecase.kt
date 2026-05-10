package ru.smart.executor.usecases.schedule

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.Timezones
import ru.smart.common.TranslationService
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.common.api.utils.toTimestampWithoutZone
import ru.smart.executor.dataproviders.postgres.repository.ScheduleModeRepository
import ru.smart.executor.dataproviders.postgres.repository.ScheduleRepository
import ru.smart.executor.entities.request.schedule.DeleteScheduleModesRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import java.util.UUID

@Service
class DeleteScheduleModesUsecase(
    private val scheduleModeRepository: ScheduleModeRepository,
    private val translationService: TranslationService,
    private val scheduleRepository: ScheduleRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(scheduleUUID: UUID, request: DeleteScheduleModesRequest) {
        logger.info("DeleteScheduleModesUsecase start executing for scheduleUUID: $scheduleUUID with request: $request")
        val user = getUserFromContextUsecase.execute()
        val schedule = scheduleRepository
            .findById(scheduleUUID)
            .orElseThrow { SmartNotFoundException(translationService.translate("validation.schedule.not.found")) }

        val modeUUIDs = request.modeUUIDs.map { it.toUUID() }.toSet()
        schedule.updatedBy = user.userName
        schedule.updated = DateTime.now(Timezones.system).toTimestampWithoutZone()
        scheduleModeRepository.deleteScheduleModes(schedule.scheduleUUID, modeUUIDs)
        logger.info("DeleteScheduleModesUsecase successfully executed for scheduleUUID: $scheduleUUID")
    }
}