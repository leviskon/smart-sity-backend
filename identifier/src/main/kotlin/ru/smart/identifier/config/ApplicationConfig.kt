package ru.smart.identifier.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.SpringBootConfiguration
import org.springframework.context.MessageSource
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.EnableAspectJAutoProxy
import org.springframework.context.annotation.Primary
import org.springframework.context.support.ReloadableResourceBundleMessageSource
import org.springframework.http.MediaType
import org.springframework.http.converter.ByteArrayHttpMessageConverter
import org.springframework.http.converter.HttpMessageConverter
import org.springframework.jdbc.datasource.DriverManagerDataSource
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import ru.smart.common.TranslationService
import ru.smart.common.errors.Errors
import ru.smart.jwt.authentication.ExcludeStrategy
import javax.annotation.PostConstruct
import javax.sql.DataSource


@SpringBootConfiguration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
@ComponentScan(
    "ru.smart.common",
    "ru.smart.permissions",
    "ru.smart.mailer"
)
@EnableAspectJAutoProxy
@EnableAsync
class ApplicationConfig(
    private val translationService: TranslationService
): WebMvcConfigurer {

    @Bean
    @Primary
    fun commonExcludeStrategy(): ExcludeStrategy {
        return ExcludeStrategy(
            urlPatterns = setOf(
                "/common/api/v1/auth/**",
                "/common/api/current-api-version/**",
                ExcludeStrategy.UrlPatterns.SWAGGER
            ),
            specialAuthUrl = "/common/api/v1/auth/auth-as-user"
        )
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder(10)
    }

    @Value("\${spring.datasource.url}")
    private val host: String = "default"
    @Value("\${spring.datasource.username}")
    private val user: String = "default"
    @Value("\${spring.datasource.password}")
    private val password: String = "default"
    @Value("\${spring.datasource.driver-class-name}")
    private val driver: String = "default"

    @Bean
    fun dataSource(): DataSource {
        val dataSource = DriverManagerDataSource()
        dataSource.setDriverClassName(driver)
        dataSource.url = host
        dataSource.username = user
        dataSource.password = password
        return dataSource
    }

    @Bean
    fun messageSource(): MessageSource {
        val messageSource = ReloadableResourceBundleMessageSource()

        messageSource.setBasename("classpath:messages")
        messageSource.setDefaultEncoding("UTF-8")
        return messageSource
    }

    @Bean
    fun validator(): LocalValidatorFactoryBean {
        val bean = LocalValidatorFactoryBean()
        bean.setValidationMessageSource(messageSource())
        return bean
    }

    override fun configureMessageConverters(converters: MutableList<HttpMessageConverter<*>?>) {
        val arrayHttpMessageConverter = ByteArrayHttpMessageConverter()
        val list: MutableList<MediaType> = ArrayList<MediaType>()
        list.add(MediaType.IMAGE_JPEG)
        list.add(MediaType.IMAGE_PNG)
        list.add(MediaType.APPLICATION_OCTET_STREAM)
        arrayHttpMessageConverter.supportedMediaTypes = list
        converters.add(arrayHttpMessageConverter)
    }

    @PostConstruct
    fun setupErrors() {
        Errors.init(translationService)
    }

}
