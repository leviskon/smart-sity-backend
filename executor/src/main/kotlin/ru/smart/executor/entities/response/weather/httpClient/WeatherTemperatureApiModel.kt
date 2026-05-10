package ru.smart.executor.entities.response.weather.httpClient

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonFormat
import java.time.LocalDateTime

@JsonIgnoreProperties(ignoreUnknown = true)
data class WeatherTemperatureApiModel(

    @JsonProperty("dt")
    val dateTimeUnix: Int,

    @JsonProperty("main")
    val main: WeatherMainApiModel,

    @JsonProperty("weather")
    val details: List<WeatherDetailsApiModel>,

    @JsonProperty("dt_txt")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    val dateTime: LocalDateTime

)