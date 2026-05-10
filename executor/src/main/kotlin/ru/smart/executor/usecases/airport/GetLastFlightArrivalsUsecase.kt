package ru.smart.executor.usecases.airport

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.domain.flightsArrivals.interfaces.FlightsArrivalRepository
import ru.smart.executor.entities.response.flights.FlightsResponse
import ru.smart.executor.util.convert.toApiModel

@Service
class GetLastFlightArrivalsUsecase(
    private val flightsArrivalRepository: FlightsArrivalRepository,
    private val translationService: TranslationService
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : FlightsResponse {
        logger.info("GetLastFlightArrivalsUsecase executing for request")

        val response = flightsArrivalRepository
            .findTopByOrderByCreatedDesc()
            .map { it.toApiModel() }
            .orElseThrow {
                SmartNotFoundException(
                    translationService.translate("validation.flights.arrivals.not.found")
                )
            }

        logger.info("GetLastFlightArrivalsUsecase executed with response: $response")
        return response
    }
}