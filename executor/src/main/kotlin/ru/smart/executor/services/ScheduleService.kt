package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.executor.entities.request.schedule.AddScheduleToDashboardsRequest
import ru.smart.executor.entities.request.schedule.CreateScheduleModeRequest
import ru.smart.executor.entities.request.schedule.CreateScheduleRequest
import ru.smart.executor.entities.request.schedule.DeleteScheduleModesRequest
import ru.smart.executor.entities.request.schedule.DeleteSchedulesRequest
import ru.smart.executor.entities.request.schedule.GetSchedulePageRequest
import ru.smart.executor.entities.response.schedule.ScheduleApiModel
import ru.smart.executor.entities.response.schedule.ScheduleDetailApiModel
import ru.smart.executor.entities.response.schedule.ScheduleModeApiModel
import ru.smart.executor.entities.request.schedule.UpdateScheduleRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.usecases.schedule.AddScheduleToDashboardsUsecase
import ru.smart.executor.usecases.schedule.CreateScheduleModeUsecase
import ru.smart.executor.usecases.schedule.CreateScheduleUsecase
import ru.smart.executor.usecases.schedule.DeleteScheduleModesUsecase
import ru.smart.executor.usecases.schedule.DeleteSchedulesUsecase
import ru.smart.executor.usecases.schedule.GetScheduleUsecase
import ru.smart.executor.usecases.schedule.GetSchedulesUsecase
import ru.smart.executor.usecases.schedule.UpdateScheduleUsecase

@Service
class ScheduleService(
    private val createScheduleUsecase: CreateScheduleUsecase,
    private val updateScheduleUsecase: UpdateScheduleUsecase,
    private val getSchedulesUsecase: GetSchedulesUsecase,
    private val getScheduleUsecase: GetScheduleUsecase,
    private val deleteSchedulesUsecase: DeleteSchedulesUsecase,
    private val createScheduleModeUsecase: CreateScheduleModeUsecase,
    private val deleteScheduleModesUsecase: DeleteScheduleModesUsecase,
    private val addScheduleToDashboardsUsecase: AddScheduleToDashboardsUsecase,
) {
    private val logger = LogManager.getLogger(this::class.java)

    fun createSchedule(request: CreateScheduleRequest) : ScheduleApiModel {
        logger.info("ScheduleService start executing CreateScheduleUsecase for request: $request")
        val scheduleResponse = createScheduleUsecase.execute(request)
        logger.info("ScheduleService successfully executed CreateScheduleUsecase for request: $request. Response: $scheduleResponse.")
        return scheduleResponse
    }

    fun updateSchedule(scheduleUUID: String, request: UpdateScheduleRequest) : ScheduleApiModel {
        logger.info("ScheduleService start executing UpdateScheduleUsecase for scheduleUUID: $scheduleUUID with request: $request")
        val scheduleResponse = updateScheduleUsecase.execute(scheduleUUID.toUUID(), request)
        logger.info("ScheduleService successfully executed UpdateScheduleUsecase for request: $request. Response: $scheduleResponse.")
        return scheduleResponse
    }

    fun getSchedules(request: GetSchedulePageRequest) : PageResponseApiModel<ScheduleApiModel>? {
        logger.info("ScheduleService start executing GetSchedulesUsecase for request: $request")
        val page = getSchedulesUsecase.execute(request)
        logger.info("ScheduleService successfully executed GetSchedulesUsecase for request: $request. Response: $page")
        return page
    }

    fun getSchedule(scheduleUUID: String): ScheduleDetailApiModel {
        logger.info("ScheduleService start executing GetScheduleUsecase for scheduleUUID: $scheduleUUID")
        val scheduleResponse = getScheduleUsecase.execute(scheduleUUID.toUUID())
        logger.info("ScheduleService successfully executed GetScheduleUsecase for scheduleUUID: $scheduleUUID. Response: $scheduleResponse")
        return scheduleResponse
    }

    fun deleteSchedules(request: DeleteSchedulesRequest) {
        logger.info("ScheduleService start executing DeleteSchedulesUsecase for request: $request")
        deleteSchedulesUsecase.execute(request)
        logger.info("ScheduleService successfully executed DeleteSchedulesUsecase for request: $request")
    }

    fun createScheduleMode(scheduleUUID: String, request: CreateScheduleModeRequest) : ScheduleModeApiModel {
        logger.info("ScheduleService start executing CreateScheduleModeUsecase for scheduleUUID: $scheduleUUID with request: $request")
        val scheduleModeResponse = createScheduleModeUsecase.execute(scheduleUUID.toUUID(), request)
        logger.info("ScheduleService successfully executed CreateScheduleModeUsecase for request: $request. Response: $scheduleModeResponse.")
        return scheduleModeResponse
    }

    fun deleteScheduleModes(scheduleUUID: String, request: DeleteScheduleModesRequest) {
        logger.info("ScheduleService start executing DeleteScheduleModesUsecase for scheduleUUID: $scheduleUUID with request: $request")
        deleteScheduleModesUsecase.execute(scheduleUUID.toUUID(), request)
        logger.info("ScheduleService successfully executed DeleteScheduleModesUsecase for scheduleUUID: $scheduleUUID")
    }

    fun addScheduleToDashboards(scheduleUUID: String, request: AddScheduleToDashboardsRequest) {
        logger.info("ScheduleService start executing AddScheduleToDashboardsUsecase for scheduleUUID: $scheduleUUID with request: $request")
        addScheduleToDashboardsUsecase.execute(scheduleUUID.toUUID(), request)
        logger.info("ScheduleService successfully executed AddScheduleToDashboardsUsecase for scheduleUUID: $scheduleUUID")
    }
}