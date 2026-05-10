package ru.smart.common.api.config

import brave.context.log4j2.ThreadContextScopeDecorator
import brave.grpc.GrpcTracing
import brave.propagation.CurrentTraceContext
import io.grpc.ClientInterceptor
import org.springframework.context.MessageSource
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.Configuration
import org.springframework.context.support.ReloadableResourceBundleMessageSource
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean
import org.springframework.web.filter.CommonsRequestLoggingFilter
import org.springframework.web.servlet.LocaleResolver
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import org.springframework.web.servlet.i18n.FixedLocaleResolver
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor
import ru.smart.common.api.utils.GRPCMetadataAPIClientInterceptor
import java.net.InetAddress
import java.util.*

@Configuration
@ComponentScan(
    "ru.smart.common.grpc",
    "ru.smart.jwt.authentication"
)
class DefaultConfiguration : WebMvcConfigurer {

    @Bean
    fun transactionClientInterceptor(): ClientInterceptor {
        return GRPCMetadataAPIClientInterceptor()
    }

    @Bean
    fun requestLoggingFilter(): CommonsRequestLoggingFilter {
        return CommonsRequestLoggingFilter().apply {
            setIncludeClientInfo(true)
            setIncludeQueryString(true)
            setIncludePayload(true)
            setIncludeHeaders(true)
            setMaxPayloadLength(1024)
            setBeforeMessagePrefix(String.format("REQUEST was got on %s\n", InetAddress.getLocalHost().hostName))
        }
    }

    //@Bean
    //override fun getValidator(): LocalValidatorFactoryBean {
    //   return LocalValidatorFactoryBean().apply {
    //        setValidationMessageSource(messageSource())
    //    }
    //}

    @Bean
    fun localeResolver(): LocaleResolver {
        return FixedLocaleResolver(Locale("ru"))
    }

    @Bean
    fun localeChangeInterceptor(): LocaleChangeInterceptor {
        return LocaleChangeInterceptor().apply {
            paramName = "lang"
        }
    }

    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(localeChangeInterceptor())
    }

    //@Bean
    //fun grpcClientSleuthInterceptor(grpcTracing: GrpcTracing): ClientInterceptor {
    //    return grpcTracing.newClientInterceptor()
    //}

    @Bean
    fun scopeDecorator(): CurrentTraceContext.ScopeDecorator {
        return ThreadContextScopeDecorator.create()
    }

}
