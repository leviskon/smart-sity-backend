package ru.smart.mailer.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.SpringBootConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.JavaMailSenderImpl
import java.util.*


@SpringBootConfiguration
class MailConfig {

    @Value("\${mail.host}")
    private val mailHost: String = "default"
    @Value("\${mail.port}")
    private val mailPort: Int = 0

    @Bean
    fun javaMailSender(): JavaMailSender {

        val mailSender = JavaMailSenderImpl()
        mailSender.host = mailHost
        mailSender.port = mailPort

        val props = mailSender.javaMailProperties;
        props["mail.debug"] = "true"
        props["javax.net.ssl.debug"] = "all"
        props["mail.smtp.auth"] = "true"
        props["mail.smtp.connectiontimeout"] = "60000"
        props["mail.smtp.timeout"] = "60000"
        props["mail.transport.protocol"] = "smtps"
        props["mail.smtp.socketFactory.class"] = "javax.net.ssl.SSLSocketFactory"
        props["mail.smtp.socketFactory.fallback"] = "false"
        props["mail.smtp.ssl.enable"] = "true"
        props["mail.mime.charset"] = "UTF-8"
        props["java.security.debug"] = "all"
        props["logging.properties"] = "all"

        return mailSender
    }


}
