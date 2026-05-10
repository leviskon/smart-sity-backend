package ru.smart.executor.usecases.content

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.domain.content.interfaces.ContentRepository
import ru.smart.executor.entities.response.content.ContentCounterApiModel
import ru.smart.common.api.utils.toStartTimestamp
import java.time.LocalDate

//TODO: Unit tests have to be done
@Service
class GetContentCounterUsecase(
    private val contentRepository: ContentRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : ContentCounterApiModel {
        logger.info("GetContentCounterUsecase executing by present date")
        val presentDate = LocalDate.now()

        val countsApiModel = contentRepository.findCountsByPresentDate(
            presentDate = presentDate.toStartTimestamp(),
            presentDatePlusWeek = presentDate.plusWeeks(1).toStartTimestamp(),
        ).map { counts ->
            ContentCounterApiModel(
                activeCount = counts.getActiveCount() ?: 0,
                waitingCount = counts.getWaitingCount() ?: 0,
                warningCount = counts.getWarningCount() ?: 0
            )
        }.orElse(ContentCounterApiModel(0,0,0))

        return countsApiModel
    }

}