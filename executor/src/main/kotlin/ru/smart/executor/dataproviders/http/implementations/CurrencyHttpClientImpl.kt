package ru.smart.executor.dataproviders.http.implementations

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import ru.smart.executor.entities.response.currency.CurrencyApiModel
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.core.publisher.Mono
import ru.smart.executor.dataproviders.http.CurrencyHttpClient
import java.util.Optional

@Component
class CurrencyHttpClientImpl(
    @Qualifier("currencyWebClient") private val webClient: WebClient
) : CurrencyHttpClient {

    @Value("\${appsettings.currency.api.bearer-token}")
    private lateinit var bearerToken: String
    private val logger = LogManager.getLogger(this::class.java)

    override fun findNbKrCurrencies(): Mono<Optional<CurrencyApiModel>> {
        logger.info("CurrencyHttpClient executing findNbKrCurrencies method.")
        val result = webClient.get()
            .uri("/central")
            .headers{ headers -> headers.setBearerAuth(bearerToken)}
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .onStatus({ status -> status.isError }, { clientResponse ->
                // Handling error response status
                val error = "findNbKrCurrencies error response code: ${clientResponse.statusCode().value()}; ${clientResponse.bodyToMono<String>()}"
                logger.error(error)
                Mono.just(throw Exception(error))
            })
            .bodyToMono(object : ParameterizedTypeReference<Optional<CurrencyApiModel>>() {})
            .onErrorResume { error ->
                logger.error("findNbKrCurrencies method request completed with error response: ${error.message}")
                Mono.just(Optional.empty<CurrencyApiModel>())
            }
        return result
    }

}