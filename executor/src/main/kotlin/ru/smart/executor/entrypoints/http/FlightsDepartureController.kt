package ru.smart.executor.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.smart.executor.entities.response.flights.FlightsResponse
import ru.smart.executor.services.FlightsDepartureService

@RestController
@RequestMapping("/smart-city/api/v1/flights-departures")
class FlightsDepartureController(
    private val flightsDepartureService: FlightsDepartureService
) {

    private val logger = LogManager.getLogger(this.javaClass)

    @GetMapping()
    @Operation(
        summary = "Get last flights departures",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getLastFlightsDepartures(
        @RequestHeader header: HttpHeaders,
    ) : FlightsResponse {
        logger.info("Host ${header.host} has got GET 'Last flights departures' request")
        val response = flightsDepartureService.getLastFlightsDepartures()
        logger.info("Send response after get last flights departures. FlightsResponse: $response")
        return response
    }
}