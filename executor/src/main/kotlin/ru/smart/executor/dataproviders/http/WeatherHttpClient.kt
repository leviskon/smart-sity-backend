package ru.smart.executor.dataproviders.http

import reactor.core.publisher.Mono
import ru.smart.executor.entities.response.weather.httpClient.WeatherForecastApiModel
import java.util.Optional

interface WeatherHttpClient {

    fun findFiveDayWeatherForecast() : Mono<Optional<WeatherForecastApiModel>>

}