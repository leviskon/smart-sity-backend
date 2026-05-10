package ru.smart.jwt.authentication.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import ru.smart.jwt.authentication.ExcludeStrategy

@Configuration
class JwtAuthenticationConfig {

    @Bean
    fun excludeStrategy(): ExcludeStrategy {
        return ExcludeStrategy.Default
    }
}
