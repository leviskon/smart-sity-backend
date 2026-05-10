package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.usecases.airport.GetLastFlightArrivalsUsecase
import ru.smart.executor.entities.response.flights.FlightsResponse

@Service
class FlightsArrivalService(
    private val getLastFlightArrivalsUsecase: GetLastFlightArrivalsUsecase
) {

    private val logger = LogManager.getLogger(this.javaClass)

    fun getLastFlightsArrivals() : FlightsResponse {
        logger.info("FlightsArrivalService.getLastFlightsArrivals executing GetLastFlightArrivalsUsecase")
        return getLastFlightArrivalsUsecase.execute()
    }
}