package ru.smart.executor.dataproviders.http.implementations

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono
import ru.smart.common.entities.ArrivalsLangPathEnum
import ru.smart.common.entities.DeparturesPathEnum
import ru.smart.executor.dataproviders.http.AirportHttpClient
import java.nio.charset.Charset
import java.util.Optional

@Component
class AirportHttpClientImpl(
    @Qualifier("airportWebClient") private val webClient: WebClient,
    private val objectMapper: ObjectMapper,
) : AirportHttpClient {

    private val logger = LogManager.getLogger(this.javaClass)
    private val win1251: Charset = Charset.forName("windows-1251")

    override fun fetchLastFlightsDepartures(path: DeparturesPathEnum) =
        fetch("/${path.value}", "FlightsDepartures")

    override fun fetchLastFlightsArrivals(path: ArrivalsLangPathEnum) =
        fetch("/${path.value}", "FlightsArrivals")

    private fun fetch(path: String, tag: String): Mono<Optional<JsonNode>> {
        return webClient
            .get()
            .uri(path)
            .accept(MediaType.ALL)
            .retrieve()
            .onStatus({ it.isError }) { resp ->
                resp.bodyToMono(String::class.java)
                    .defaultIfEmpty("")
                    .flatMap { body ->
                        val msg = "$tag error ${resp.statusCode().value()}: $body"
                        logger.error(msg)
                        Mono.error(RuntimeException(msg))
                    }
            }
            .bodyToMono(ByteArray::class.java)
            .map { bytes ->
                val decoded = String(bytes, win1251)
                objectMapper.readTree(decoded)
            }
            .map { node -> Optional.of(node) }
            .doOnSuccess { _ ->
                logger.info("$tag request from airportWebClient executed successfully: path=$path")
            }
            .onErrorResume { e ->
                logger.error("$tag request failed", e)
                Mono.just(Optional.empty())
            }
    }
}
