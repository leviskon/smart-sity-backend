package ru.smart.executor.usecases.schedule

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.executor.dataproviders.postgres.entities.SmartSchedule
import ru.smart.executor.dataproviders.postgres.repository.ScheduleRepository
import ru.smart.executor.dataproviders.postgres.spec.schedule.ScheduleSpec
import ru.smart.executor.domain.common.spec.SpecBuilder
import ru.smart.executor.entities.PageMapper
import ru.smart.executor.entities.PageableBuilder
import ru.smart.executor.entities.request.schedule.GetSchedulePageRequest
import ru.smart.executor.entities.response.schedule.ScheduleApiModel
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.util.convert.toScheduleApiModel

@Service
class GetSchedulesUsecase(
    private val scheduleRepository: ScheduleRepository,
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional(readOnly = true)
    fun execute(request: GetSchedulePageRequest) : PageResponseApiModel<ScheduleApiModel> {
        logger.info("GetSchedulesUsecase start executing for request: $request")

        val spec = SpecBuilder.init<SmartSchedule>()
            .and(ScheduleSpec.hasNameLike(request.search))
            .build()

        val schedulePage = PageableBuilder(SmartSchedule::class)
            .setPageRequest(request)
            .setFinalField("scheduleUUID")
            .build()
            .let { pageable ->
                scheduleRepository.findAll(spec, pageable)
                    .let { page -> PageMapper.map(page) { it.toScheduleApiModel() } }
            }

        logger.info("GetSchedulesUsecase successfully executed for request: $request with response: $schedulePage")
        return schedulePage
    }
}