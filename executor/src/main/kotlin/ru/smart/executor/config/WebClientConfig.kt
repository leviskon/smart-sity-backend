package ru.smart.executor.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient

@Configuration
class WebClientConfig {

    @Value("\${appsettings.currency.api.base-url}")
    private lateinit var currencyApiBaseUrl: String

    @Value("\${appsettings.weather.open-weather-map-api.base-url}")
    private lateinit var weatherApiBaseUrl: String

    @Value("\${appsettings.airport.base-url}")
    private lateinit var airportBaseUrl: String

    @Bean
    fun currencyWebClient(): WebClient {
        return WebClient.builder()
            .baseUrl(currencyApiBaseUrl)
            .build()
    }

    @Bean
    fun weatherWebClient(): WebClient {
        return WebClient.builder()
            .baseUrl(weatherApiBaseUrl)
            .build()
    }

    @Bean
    fun airportWebClient(): WebClient {
        return WebClient.builder()
            .baseUrl(airportBaseUrl)
            .build()
    }
}