package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.usecases.airport.GetLastFlightsDeparturesUsecase
import ru.smart.executor.entities.response.flights.FlightsResponse

@Service
class FlightsDepartureService(
    private val getLastFlightsDeparturesUsecase: GetLastFlightsDeparturesUsecase
) {

    private val logger = LogManager.getLogger(this.javaClass)

    fun getLastFlightsDepartures() : FlightsResponse {
        logger.info("FlightsDepartureService.getLastFlightsDepartures executing GetLastFlightsDeparturesUsecase")
        return getLastFlightsDeparturesUsecase.execute()
    }
}