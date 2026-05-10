package ru.smart.executor.usecases

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.entities.response.MainPageApiModel
import ru.smart.executor.services.ContentService
import ru.smart.executor.usecases.currency.GetLastCurrencySettingsUsecase
import ru.smart.executor.usecases.weather.GetWeatherSettingsUsecase

//TODO: Unit tests have to be done
@Service
class GetMainPageUsecase(
    private val contentService: ContentService,
    private val getLastCurrencySettingsUsecase: GetLastCurrencySettingsUsecase,
    private val getWeatherSettingsUsecase: GetWeatherSettingsUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : MainPageApiModel {
        logger.info("GetMainPageUsecase executing")
        val countsApiModel = contentService.getDashboardContentCounter()
        val currencySettings = getLastCurrencySettingsUsecase.execute()
        val weatherSettings = getWeatherSettingsUsecase.execute()
        return MainPageApiModel(
            counter = countsApiModel,
            currencies = currencySettings,
            weathers = weatherSettings,
        )
    }

}