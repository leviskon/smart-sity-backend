package ru.smart.mailer

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.MapperFeature
import com.fasterxml.jackson.dataformat.xml.JacksonXmlModule
import com.fasterxml.jackson.dataformat.xml.XmlMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import io.netty.channel.ChannelOption
import io.netty.handler.timeout.ReadTimeoutHandler
import io.netty.handler.timeout.WriteTimeoutHandler
import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.client.reactive.ReactorClientHttpConnector
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.ClientResponse
import org.springframework.web.reactive.function.client.WebClient
import reactor.netty.http.client.HttpClient
import reactor.netty.tcp.TcpClient
import ru.smart.mailer.entities.SmsResultApiModel
import javax.annotation.PostConstruct

@Service
class SmsClient(
    @Value("\${sms.host}") val smsHost: String,
    @Value("\${sms.email}") val smsEmail: String,
    @Value("\${sms.password}") val smsPassword: String,
    @Value("\${sms.sender}") val smsSender: String,
) {

    private val LOG = LogManager.getLogger(this::class.java)

    private lateinit var webClient: WebClient
    private var httpResponseHeaders: ClientResponse.Headers? = null

    internal val kotlinXmlMapper = XmlMapper(JacksonXmlModule().apply {
        setDefaultUseWrapper(false)
    }).registerKotlinModule()
        .configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true)
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    @PostConstruct
    fun postConstruct() {

        val timeoutClient = TcpClient.create()
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 30000)
            .doOnConnected { connection ->
                connection.addHandlerLast(ReadTimeoutHandler(30))
                    .addHandlerLast(WriteTimeoutHandler(30))
            }

        webClient = WebClient.builder()
            .baseUrl(smsHost)
            .clientConnector(ReactorClientHttpConnector(HttpClient.from(timeoutClient)))
            .filter { request, next ->
                next.exchange(request)
                    .map { response ->
                        httpResponseHeaders = response.headers()
                        response
                    }
            }
            .build()
    }

    fun sendSMS(
        phoneNumber: String,
        contentText: String
    ): String {

        val phone = phoneNumber.replace("(","").replace(")","")
                                .replace("-","").replace("+","")
                                .replace(" ","")

        LOG.info("Send sms to phone: $phone")
        val requestName = "/?method=push_msg&email=$smsEmail&password=$smsPassword&text=$contentText&phone=$phone&sender_name=$smsSender"

        try {
            val clientResponse = webClient
                .post()
                .uri(requestName)
                .accept(MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML)
                .exchange().block()
                ?: return "Error send sms $requestName"

            if (clientResponse.statusCode() != HttpStatus.OK) {
                val responseWarnResult = clientResponse.bodyToMono(String::class.java).block()
                LOG.error("Error send sms to phone: $phone", responseWarnResult)
                return "Error send sms $requestName: $responseWarnResult"
            }

            val result = clientResponse.bodyToMono(String::class.java).block()
            val smsResult = kotlinXmlMapper.readValue(result, SmsResultApiModel::class.java)
            if (smsResult.resultMessage.errorCode != "0") {
                return smsResult.resultMessage.errorText
            }
        } catch (ex: Exception) {
            LOG.error("Error send sms to phone: $phone", ex.stackTrace)
            return "Error send sms $requestName: ${ex.message}"
        }
        return ""
    }

}

