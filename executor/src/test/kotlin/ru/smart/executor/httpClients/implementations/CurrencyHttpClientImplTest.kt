package ru.smart.executor.httpClients.implementations

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.core.io.ClassPathResource
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import ru.smart.executor.dataproviders.http.implementations.CurrencyHttpClientImpl
import ru.smart.executor.entities.response.currency.CurrencyApiModel
import java.nio.charset.StandardCharsets

class CurrencyHttpClientImplTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var webClient: WebClient
    private val objectMapper = ObjectMapper()
    private lateinit var currencyHttpClientImpl: CurrencyHttpClientImpl

    @BeforeEach
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        webClient = WebClient
            .builder()
            .baseUrl(mockWebServer.url("/").toString())
            .build()
        currencyHttpClientImpl = CurrencyHttpClientImpl(webClient)
        currencyHttpClientImpl::class.java.getDeclaredField("bearerToken").apply {
            isAccessible = true
            set(currencyHttpClientImpl, "testBearerToken")
        }
    }

    @AfterEach
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun shouldReturnExpectedResponseWhenFindNbKrCurrencies() {
        // Arrange
        val jsonContent = ClassPathResource("data/currencies.json")
            .inputStream
            .bufferedReader(StandardCharsets.UTF_8)
            .use { it.readText() }

        val mockResponse = MockResponse()
            .setResponseCode(HttpStatus.OK.value())
            .setBody(jsonContent)
            .addHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)

        val expectedResponse: CurrencyApiModel = objectMapper.readValue(jsonContent)

        mockWebServer.enqueue(mockResponse)

        // Act
        val response = currencyHttpClientImpl.findNbKrCurrencies().block()
        val result = response?.get()

        // Assert
        assert(response != null)
        assertEquals(expectedResponse.eur, result?.eur)
        assertEquals(expectedResponse.usd, result?.usd)
        assertEquals(expectedResponse.rub, result?.rub)
        assertEquals(expectedResponse.kzt, result?.kzt)
    }

    @Test
    fun shouldReturnsEmptyOptionalWhenServerIsUnavailable() {
        // Arrange
        mockWebServer.enqueue(MockResponse()
            .setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))

        // Act
        val response = currencyHttpClientImpl.findNbKrCurrencies().block()

        // Assert
        assert(response != null)
        assert(response!!.isEmpty)
    }

    @Test
    fun shouldReturnsEmptyOptionalWhenIsResponseStatusInternalServerError() {
        // Arrange
        val mockResponse = MockResponse()
            .setResponseCode(HttpStatus.INTERNAL_SERVER_ERROR.value())

        mockWebServer.enqueue(mockResponse)

        // Act
        val response = currencyHttpClientImpl.findNbKrCurrencies().block()

        // Assert
        assert(response != null)
        assert(response!!.isEmpty)
    }

    @Test
    fun shouldReturnsEmptyOptionalWhenIsResponseStatusNotFoundError() {
        // Arrange
        val mockResponse = MockResponse()
            .setResponseCode(HttpStatus.NOT_FOUND.value())

        mockWebServer.enqueue(mockResponse)

        // Act
        val response = currencyHttpClientImpl.findNbKrCurrencies().block()

        // Assert
        assert(response != null)
        assert(response!!.isEmpty)
    }
}
