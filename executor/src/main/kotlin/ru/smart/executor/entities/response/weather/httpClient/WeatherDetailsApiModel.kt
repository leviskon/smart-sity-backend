package ru.smart.executor.entities.response.weather.httpClient

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class WeatherDetailsApiModel(

    @JsonProperty("description")
    val description: String = "",

    @JsonProperty("icon")
    val icon: String = ""

)