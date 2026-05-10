package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import ru.smart.executor.usecases.weather.SaveWeatherFromHttpClientUsecase

@Service
class WeatherScheduledService(
    private val saveWeatherFromHttpClientUsecase: SaveWeatherFromHttpClientUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    @Scheduled(cron = "\${appsettings.weather.cron}")
    fun fetchWeatherForecast() {
        logger.info("WeatherScheduledService executing saveWeatherFromHttpClientUsecase at Scheduled time.")
        saveWeatherFromHttpClientUsecase.execute()
        logger.info("WeatherScheduledService completed execute saveWeatherFromHttpClientUsecase.")
    }

}