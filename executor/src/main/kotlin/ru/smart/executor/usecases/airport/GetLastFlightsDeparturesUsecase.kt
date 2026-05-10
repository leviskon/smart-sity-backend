package ru.smart.executor.usecases.airport

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.executor.domain.flightsDeparture.interfaces.FlightsDepartureRepository
import ru.smart.executor.entities.response.flights.FlightsResponse
import ru.smart.executor.util.convert.toApiModel

@Service
class GetLastFlightsDeparturesUsecase(
    private val flightsDepartureRepository: FlightsDepartureRepository,
    private val translationService: TranslationService,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : FlightsResponse {
        logger.info("GetLastFlightsDeparturesUsecase executing for request")

        val response = flightsDepartureRepository
            .findTopByOrderByCreatedDesc()
            .map { it.toApiModel() }
            .orElseThrow {
                SmartNotFoundException(
                    translationService.translate("validation.flights.departures.not.found")
                )
            }

        logger.info("GetLastFlightsDeparturesUsecase executed with response: $response")
        return response
    }
}