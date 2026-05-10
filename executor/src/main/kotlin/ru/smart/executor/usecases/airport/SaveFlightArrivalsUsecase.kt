package ru.smart.executor.usecases.airport

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono
import reactor.core.scheduler.Schedulers
import ru.smart.common.entities.ArrivalsLangPathEnum
import ru.smart.executor.dataproviders.http.AirportHttpClient
import ru.smart.executor.domain.flightsArrivals.entities.SmartFlightsArrival
import ru.smart.executor.domain.flightsArrivals.interfaces.FlightsArrivalRepository
import java.util.Optional

@Service
class SaveFlightArrivalsUsecase(
    private val airportHttpClient: AirportHttpClient,
    private val flightsArrivalRepository: FlightsArrivalRepository
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun executeAsync(): Mono<Void> {
        logger.info("SaveFlightArrivalsUsecase executing async for request")

        val en = airportHttpClient
            .fetchLastFlightsArrivals(ArrivalsLangPathEnum.ARRIVAL_EN)
            .onErrorReturn(Optional.empty())

        val ru = airportHttpClient
            .fetchLastFlightsArrivals(ArrivalsLangPathEnum.ARRIVAL_RU)
            .onErrorReturn(Optional.empty())

        val kg = airportHttpClient
            .fetchLastFlightsArrivals(ArrivalsLangPathEnum.ARRIVAL_KG)
            .onErrorReturn(Optional.empty())

        return Mono.zip(en, ru, kg)
            .flatMap { tuple ->
                Mono.fromCallable {
                    val enNode = tuple.t1.orElse(null)
                    val ruNode = tuple.t2.orElse(null)
                    val kgNode = tuple.t3.orElse(null)

                    val last = flightsArrivalRepository
                        .findTopByOrderByCreatedDesc()
                        .orElse(null)

                    if (ruNode == null && enNode == null && kgNode == null) {
                        logger.warn("SaveFlightArrivalsUsecase executed: no flight arrivals fetched for saving")
                        return@fromCallable
                    }

                    if (last != null) {
                        val candidate = SmartFlightsArrival.create(
                            ru = ruNode ?: last.ru,
                            en = enNode ?: last.en,
                            kg = kgNode ?: last.kg
                        )

                        if (!last.isEqual(candidate)) {
                            flightsArrivalRepository.save(candidate)
                            logger.info("SaveFlightArrivalsUsecase executed: saved new last flight arrivals (uuid=${candidate.id})")
                            return@fromCallable
                        }

                        logger.info("SaveFlightArrivalsUsecase executed: no new changes detected, save skipped")
                        return@fromCallable
                    }

                    val candidate = SmartFlightsArrival.create(
                        ru = ruNode,
                        en = enNode,
                        kg = kgNode
                    )

                    flightsArrivalRepository.save(candidate)
                    logger.info("SaveFlightArrivalsUsecase executed: no last flight arrivals found, saved new record (uuid=${candidate.id})")
                    return@fromCallable
                }.subscribeOn(Schedulers.boundedElastic()).then()
            }
            .doOnError { e -> logger.error("SaveFlightArrivalsUsecase executed with error", e) }
    }
}