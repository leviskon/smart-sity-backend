package ru.smart.executor.usecases.dashboard

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartDateTimeUtil
import ru.smart.common.entities.DashboardSettingTypeEnum
import ru.smart.executor.dataproviders.postgres.repository.ScheduleModeRepository
import ru.smart.executor.entities.response.schedule.ScheduleModeSettingApiModel
import ru.smart.executor.entities.response.setting.SettingApiModel
import java.util.UUID

@Service
class GetDashboardScheduleModeSettingUsecase(
    private val scheduleModeRepository: ScheduleModeRepository,
) {
    private val mapper = jacksonObjectMapper()
    private val logger = LogManager.getLogger(this::class.java)

    fun execute(scheduleUUID: UUID?) : List<SettingApiModel>? {
        logger.info("GetDashboardScheduleModeSettingUsecase start executing for scheduleUUID: $scheduleUUID")

        if (scheduleUUID == null) {
            logger.info("GetDashboardScheduleModeSettingUsecase successfully executed for scheduleUUID: $scheduleUUID schedule mode not set")
            return null
        }

        val scheduleModes = scheduleModeRepository.findAllByScheduleUUID(scheduleUUID)

        if (scheduleModes.isEmpty()) {
            logger.info("GetDashboardScheduleModeSettingUsecase successfully executed for scheduleUUID: $scheduleUUID schedule mode not found")
            return null
        }

        val settings = scheduleModes.map { scheduleMode ->
            val startDateTime = SmartDateTimeUtil.getCurrentDateTimeFullFormatFromTime(scheduleMode.startTime)
            val endDateTime = SmartDateTimeUtil.getCurrentDateTimeFullFormatFromTime(scheduleMode.endTime)

            val scheduleModeSetting = ScheduleModeSettingApiModel(
                startDateTime = startDateTime,
                endDateTime = endDateTime,
                opacity = scheduleMode.modeValue
            )
            SettingApiModel(
                settingType = DashboardSettingTypeEnum.SCHEDULE_DARK,
                settingName = "$startDateTime - $endDateTime",
                settingValue = mapper.writeValueAsString(scheduleModeSetting)
            )
        }

        logger.info("GetDashboardScheduleModeSettingUsecase successfully executed for scheduleUUID: $scheduleUUID")
        return settings
    }
}