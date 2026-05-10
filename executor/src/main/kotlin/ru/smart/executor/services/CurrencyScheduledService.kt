package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import ru.smart.executor.usecases.currency.SaveCurrencyFromHttpClientUsecase

@Service
class CurrencyScheduledService(
    private val saveCurrencyFromHttpClientUsecase: SaveCurrencyFromHttpClientUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)

    //@Scheduled(cron = "0 0 6,15 * * MON-FRI")
    @Scheduled(cron = "\${appsettings.currency.cron}")
    fun fetchCurrencies() {
        logger.info("CurrencyScheduledService execute saveCurrencyFromHttpClientUsecase at Scheduled time.")
        saveCurrencyFromHttpClientUsecase.execute()
        logger.info("CurrencyScheduledService completed execute saveCurrencyFromHttpClientUsecase.")
    }

}