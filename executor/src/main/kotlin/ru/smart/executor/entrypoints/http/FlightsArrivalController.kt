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
import ru.smart.executor.services.FlightsArrivalService

@RestController
@RequestMapping("/smart-city/api/v1/flights-arrivals")
class FlightsArrivalController(
    private val flightsArrivalService: FlightsArrivalService
) {

    private val logger = LogManager.getLogger(this.javaClass)

    @GetMapping()
    @Operation(
        summary = "Get last flights arrivals",
        security = [SecurityRequirement(name = "bearerAuth")]
    )
    @PreAuthorize("hasAuthority('DASHBOARD.READ')")
    fun getLastFlightsArrivals(
        @RequestHeader header: HttpHeaders,
    ) : FlightsResponse {
        logger.info("Host ${header.host} has got GET 'Last flights arrivals' request")
        val response = flightsArrivalService.getLastFlightsArrivals()
        logger.info("Send response after get last flights arrivals. FlightsResponse: $response")
        return response
    }
}