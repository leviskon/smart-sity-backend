package ru.smart.executor.usecases.weather

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.postgres.repository.WeatherRepository
import ru.smart.executor.dataproviders.http.WeatherHttpClient
import ru.smart.executor.util.convert.toEntityModel

@Service
class SaveWeatherFromHttpClientUsecase(
    private val weatherRepository: WeatherRepository,
    private val weatherHttpClient: WeatherHttpClient,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() {
        logger.info("GetCurrenciesUsecase executing WeatherHttpClient.findFiveDayWeatherForecast.")
        weatherHttpClient
            .findFiveDayWeatherForecast()
            .subscribe { optionalResponse ->
                optionalResponse.ifPresent { response ->
                    val weather = response.weatherTemperatures.map { it.toEntityModel() }
                    weatherRepository.saveAll(weather)
                    logger.info("SaveWeatherFromHttpClientUsecase successfully saved weather data to the database.")
                }
            }
    }

}