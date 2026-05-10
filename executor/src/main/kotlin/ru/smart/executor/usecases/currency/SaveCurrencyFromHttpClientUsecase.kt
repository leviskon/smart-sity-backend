package ru.smart.executor.usecases.currency

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.postgres.repository.CurrencyRepository
import ru.smart.executor.dataproviders.http.CurrencyHttpClient
import ru.smart.executor.util.convert.toEntityModel

@Service
class SaveCurrencyFromHttpClientUsecase(
    private val currencyRepository: CurrencyRepository,
    private val currencyHttpClient: CurrencyHttpClient,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() {
        logger.info("Execute SaveCurrencyFromHttpClientUsecase.")
        currencyHttpClient
            .findNbKrCurrencies()
            .subscribe { optionalResponse ->
                optionalResponse.ifPresent { response ->
                    val currency = response.toEntityModel()
                    currencyRepository.save(currency)
                }
            }
    }

}