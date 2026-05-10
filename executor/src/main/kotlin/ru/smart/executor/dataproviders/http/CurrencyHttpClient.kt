package ru.smart.executor.dataproviders.http

import reactor.core.publisher.Mono
import ru.smart.executor.entities.response.currency.CurrencyApiModel
import java.util.Optional

interface CurrencyHttpClient {

    fun findNbKrCurrencies() : Mono<Optional<CurrencyApiModel>>

}