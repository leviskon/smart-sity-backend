package ru.smart.common.api.config

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType
import io.swagger.v3.oas.annotations.security.SecurityScheme
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springdoc.core.GroupedOpenApi
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
class OpenApiConfig {

    @Value("\${mobile.service-name}")
    private val serviceName: String = "service"

    @Bean
    fun customOpenAPI(): OpenAPI = OpenAPI()
        .info(Info().title("Smart-City $serviceName API")
            .version("v1")
            .description("Specification for Smart-City $serviceName API"))

    @Bean
    fun publicApiV1(): GroupedOpenApi = GroupedOpenApi.builder()
        .group("v1")
        .pathsToMatch("/smart-city/api/v1/**")
        .build()

    @Bean
    fun publicApiV2(): GroupedOpenApi = GroupedOpenApi.builder()
        .group("v2")
        .pathsToMatch("/smart-city/api/v2/**")
        .build()
}