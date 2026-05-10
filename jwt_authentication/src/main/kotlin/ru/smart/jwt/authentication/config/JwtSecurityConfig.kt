package ru.smart.jwt.authentication.config

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.builders.WebSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.access.channel.ChannelProcessingFilter
import ru.smart.jwt.authentication.ExcludeStrategy
import ru.smart.jwt.authentication.filter.JwtAuthorizationHeaderFilter
import ru.smart.jwt.authentication.filter.SimpleCORSFilter
import ru.smart.jwt.authentication.usecase.AuthenticateUseCase

@EnableWebSecurity
class JwtSecurityConfig(
    @Value("\${mobile.service-name}")
    val serviceName: String,
    private val excludeStrategy: ExcludeStrategy,
    private val authenticateUseCase: AuthenticateUseCase
) : WebSecurityConfigurerAdapter() {

    private val LOG = LogManager.getLogger(this::class.java)

    @Throws(Exception::class)
    override fun configure(http: HttpSecurity) {
        LOG.info("configure")
        http
            .csrf()
            .disable()
            .exceptionHandling()
            .and()
            .addFilterBefore(SimpleCORSFilter, ChannelProcessingFilter::class.java)
            .addFilter(
                JwtAuthorizationHeaderFilter(
                    serviceName = serviceName,
                    authManager = authenticationManager(),
                    authenticateUseCase = authenticateUseCase,
                    excludeStrategy = excludeStrategy
                )
            )
            .sessionManagement()
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)

    }

    @Throws(Exception::class)
    override fun configure(web: WebSecurity) {
        web.ignoring().antMatchers(ExcludeStrategy.UrlPatterns.SWAGGER)
    }

}
