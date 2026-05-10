package ru.smart.executor.entities.response.weather.httpClient

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class WeatherForecastApiModel(

    @JsonProperty("list")
    val weatherTemperatures: List<WeatherTemperatureApiModel>

)