package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import ru.smart.executor.usecases.airport.SaveFlightArrivalsUsecase
import ru.smart.executor.usecases.airport.SaveFlightsDeparturesUsecase

@Service
class AirportScheduledService(
    private val saveLastFlightArrivalsUsecase: SaveFlightArrivalsUsecase,
    private val saveLastFlightsDeparturesUsecase: SaveFlightsDeparturesUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Scheduled(cron = "\${appsettings.airport.arrivals.cron}")
    fun saveFlightArrivals() {
        logger.info("AirportScheduledService.saveFlightArrivals executing async SaveFlightArrivalsUsecase")
        saveLastFlightArrivalsUsecase
            .executeAsync()
            .doOnTerminate {
                logger.info("AirportScheduledService.saveFlightArrivals executed async SaveFlightArrivalsUsecase")
            }
            .doOnError { e ->
                logger.error("AirportScheduledService.saveFlightArrivals executed with error", e)
            }
            .subscribe()
    }

    @Scheduled(cron = "\${appsettings.airport.departures.cron}")
    fun saveFlightsDepartures() {
        logger.info("AirportScheduledService.saveFlightsDepartures executing async SaveLastFlightsDeparturesUsecase")
        saveLastFlightsDeparturesUsecase
            .executeAsync()
            .doOnTerminate {
                logger.info("AirportScheduledService.saveFlightsDepartures executed async SaveLastFlightsDeparturesUsecase")
            }
            .doOnError { e ->
                logger.error("AirportScheduledService.saveFlightsDepartures executed with error", e)
            }
            .subscribe()
    }
}