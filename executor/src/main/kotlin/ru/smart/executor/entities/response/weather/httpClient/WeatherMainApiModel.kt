package ru.smart.executor.entities.response.weather.httpClient

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class WeatherMainApiModel(

    @JsonProperty("temp")
    val temp: Double = 0.0,

    @JsonProperty("temp_min")
    val tempMin: Double = 0.0,

    @JsonProperty("temp_max")
    val tempMax: Double = 0.0

)