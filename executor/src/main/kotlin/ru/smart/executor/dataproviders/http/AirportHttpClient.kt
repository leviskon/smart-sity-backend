package ru.smart.executor.dataproviders.http

import com.fasterxml.jackson.databind.JsonNode
import reactor.core.publisher.Mono
import ru.smart.common.entities.ArrivalsLangPathEnum
import ru.smart.common.entities.DeparturesPathEnum
import java.util.Optional

interface AirportHttpClient {
    fun fetchLastFlightsDepartures(path: DeparturesPathEnum): Mono<Optional<JsonNode>>

    fun fetchLastFlightsArrivals(path: ArrivalsLangPathEnum): Mono<Optional<JsonNode>>
}