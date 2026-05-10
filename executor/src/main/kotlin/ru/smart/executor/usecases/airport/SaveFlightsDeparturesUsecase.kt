package ru.smart.executor.usecases.airport

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono
import reactor.core.scheduler.Schedulers
import ru.smart.common.entities.DeparturesPathEnum
import ru.smart.executor.dataproviders.http.AirportHttpClient
import ru.smart.executor.domain.flightsDeparture.entities.SmartFlightsDeparture
import ru.smart.executor.domain.flightsDeparture.interfaces.FlightsDepartureRepository
import java.util.*

@Service
class SaveFlightsDeparturesUsecase(
    private val airportHttpClient: AirportHttpClient,
    private val fightsDepartureRepository: FlightsDepartureRepository
) {
    private val logger = LogManager.getLogger(this::class.java)

    fun executeAsync(): Mono<Void> {
        logger.info("SaveFlightsDeparturesUsecase executing async for request")

        val en = airportHttpClient
            .fetchLastFlightsDepartures(DeparturesPathEnum.DEPARTURE_EN)
            .onErrorReturn(Optional.empty())

        val ru = airportHttpClient
            .fetchLastFlightsDepartures(DeparturesPathEnum.DEPARTURE_RU)
            .onErrorReturn(Optional.empty())

        val kg = airportHttpClient
            .fetchLastFlightsDepartures(DeparturesPathEnum.DEPARTURE_KG)
            .onErrorReturn(Optional.empty())

        return Mono.zip(en, ru, kg)
            .flatMap { tuple ->
                Mono.fromCallable {
                    val last = fightsDepartureRepository
                        .findTopByOrderByCreatedDesc()
                        .orElse(null)

                    val enNode = tuple.t1.orElse(null)
                    val ruNode = tuple.t2.orElse(null)
                    val kgNode = tuple.t3.orElse(null)

                    if (ruNode == null && enNode == null && kgNode == null) {
                        logger.warn("SaveFlightsDeparturesUsecase executed: no flight departures fetched for saving")
                        return@fromCallable
                    }

                    if (last != null) {
                        val candidate = SmartFlightsDeparture.create(
                            ru = ruNode ?: last.ru,
                            en = enNode ?: last.en,
                            kg = kgNode ?: last.kg
                        )

                        if (!last.isEqual(candidate)) {
                            fightsDepartureRepository.save(candidate)
                            logger.info("SaveFlightsDeparturesUsecase executed: saved new last flight departures (uuid=${candidate.id})")
                            return@fromCallable
                        }

                        logger.info("SaveFlightsDeparturesUsecase executed: no new changes detected, save skipped")
                        return@fromCallable
                    }

                    val candidate = SmartFlightsDeparture.create(
                        ru = ruNode,
                        en = enNode,
                        kg = kgNode
                    )

                    fightsDepartureRepository.save(candidate)
                    logger.info("SaveFlightsDeparturesUsecase executed: no last flight departures found, saved new record (uuid=${candidate.id})")
                    return@fromCallable
                }.subscribeOn(Schedulers.boundedElastic()).then()
            }
            .doOnError { e -> logger.error("SaveFlightsDeparturesUsecase executed with error", e) }
    }
}
