package ru.smart.executor.usecases.schedule

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.executor.dataproviders.postgres.repository.ScheduleRepository
import ru.smart.executor.entities.request.schedule.CreateScheduleRequest
import ru.smart.executor.entities.response.schedule.ScheduleApiModel
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toSchedule
import ru.smart.executor.util.convert.toScheduleApiModel

@Service
class CreateScheduleUsecase(
    private val scheduleRepository: ScheduleRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {
    private val logger = LogManager.getLogger()

    @Transactional
    fun execute(request: CreateScheduleRequest): ScheduleApiModel {
        logger.info("CreateScheduleUsecase start executing for request: $request")
        val user = getUserFromContextUsecase.execute()
        val newSchedule = request.toSchedule(user.userName).markNew()
        scheduleRepository.saveAndFlush(newSchedule)
        val response = newSchedule.toScheduleApiModel()
        logger.info("CreateScheduleUsecase successfully executed for request $request with response $response")
        return response
    }
}