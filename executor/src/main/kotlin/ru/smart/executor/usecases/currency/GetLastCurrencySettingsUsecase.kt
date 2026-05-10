package ru.smart.executor.usecases.currency

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.entities.DashboardSettingTypeEnum
import ru.smart.executor.dataproviders.postgres.repository.CurrencyRepository
import ru.smart.executor.entities.response.setting.SettingApiModel

@Service
class GetLastCurrencySettingsUsecase(
    private val currencyRepository: CurrencyRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : List<SettingApiModel> {
        logger.info("GetLastCurrencySettingsUsecase executing currencyRepository.findTop1ByOrderByCreatedDesc")

        return currencyRepository.findTop1ByOrderByCreatedDesc().map { currency ->
            listOf(
                SettingApiModel(
                    settingType = DashboardSettingTypeEnum.CURRENCY_KZT,
                    settingName = DashboardSettingTypeEnum.CURRENCY_KZT.name.split("_").last(),
                    settingValue = currency.currencyKzt.toString()
                ),
                SettingApiModel(
                    settingType = DashboardSettingTypeEnum.CURRENCY_RUB,
                    settingName = DashboardSettingTypeEnum.CURRENCY_RUB.name.split("_").last(),
                    settingValue = currency.currencyRub.toString()
                ),
                SettingApiModel(
                    settingType = DashboardSettingTypeEnum.CURRENCY_EUR,
                    settingName = DashboardSettingTypeEnum.CURRENCY_EUR.name.split("_").last(),
                    settingValue = currency.currencyEur.toString()
                ),
                SettingApiModel(
                    settingType = DashboardSettingTypeEnum.CURRENCY_USD,
                    settingName = DashboardSettingTypeEnum.CURRENCY_USD.name.split("_").last(),
                    settingValue = currency.currencyUsd.toString()
                )
            )
        }.orElse(emptyList())
    }

}