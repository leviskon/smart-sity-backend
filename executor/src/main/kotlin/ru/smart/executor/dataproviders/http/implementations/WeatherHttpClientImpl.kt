package ru.smart.executor.dataproviders.http.implementations

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono
import ru.smart.executor.entities.response.weather.httpClient.WeatherForecastApiModel
import ru.smart.executor.dataproviders.http.WeatherHttpClient
import java.util.Optional

@Component
class WeatherHttpClientImpl(
    @Qualifier("weatherWebClient") private val webClient: WebClient
)  : WeatherHttpClient {

    @Value("\${appsettings.weather.open-weather-map-api.api-key}")
    private lateinit var apiKey: String

    @Value("\${appsettings.weather.open-weather-map-api.city}")
    private lateinit var city: String

    @Value("\${appsettings.weather.open-weather-map-api.units}")
    private lateinit var units: String

    @Value("\${appsettings.weather.open-weather-map-api.lang}")
    private lateinit var lang: String

    @Value("\${appsettings.weather.open-weather-map-api.api-version}")
    private lateinit var apiVersion: String

    @Value("\${appsettings.weather.open-weather-map-api.request-type}")
    private lateinit var requestType: String

    @Value("\${appsettings.weather.open-weather-map-api.number-of-timestamp}")
    private lateinit var numberOfTimestamp: String

    private val logger = LogManager.getLogger(this::class.java)

    override fun findFiveDayWeatherForecast(): Mono<Optional<WeatherForecastApiModel>> {
        logger.info("WeatherHttpClient executing findFiveDayWeatherForecast method.")
        return webClient.get()
            .uri("/$apiVersion/$requestType?q=$city&appid=$apiKey&units=$units&lang=$lang&cnt=$numberOfTimestamp")
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .bodyToMono(object : ParameterizedTypeReference<Optional<WeatherForecastApiModel>>() {})
            .onErrorResume { error ->
                logger.error("findFiveDayWeatherForecast method API request completed with error response: ${error.message}")
                Mono.just(Optional.empty<WeatherForecastApiModel>())
            }
    }
}
