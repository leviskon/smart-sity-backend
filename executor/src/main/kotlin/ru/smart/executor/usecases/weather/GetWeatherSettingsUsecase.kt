package ru.smart.executor.usecases.weather

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.entities.DashboardSettingTypeEnum
import ru.smart.executor.dataproviders.postgres.repository.WeatherRepository
import ru.smart.executor.entities.response.setting.SettingApiModel
import ru.smart.common.api.utils.toStringFormat

@Service
class GetWeatherSettingsUsecase(
    private val weatherRepository: WeatherRepository
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : List<SettingApiModel> {
        logger.info("GetWeatherSettingsUsecase executing weatherRepository.findTop32ByOrderByWeatherDateTimeDesc")

        val weatherForecast = weatherRepository.findTop32ByOrderByCreatedDesc()
        val groupedByDate = weatherForecast.groupBy { it.weatherDateTime.toLocalDate() }
        val fiveDaysForecast = groupedByDate.values
            .mapNotNull { group -> group.firstOrNull() }
            .sortedBy { it.weatherDateTimeUnix }

        val settings = mutableListOf<SettingApiModel>()
        val dashboardSettingTypes = DashboardSettingTypeEnum.getOrderedWeatherTypes()

        if (fiveDaysForecast.size < 4) {
            logger.warn("GetWeatherSettingsUsecase executed, request empty list. Less than 4 days of weather forecast available.")
            return emptyList()
        }

        for ((day, type) in (dashboardSettingTypes.indices step 2).withIndex()) {

            settings.add(
                SettingApiModel(
                    settingType = dashboardSettingTypes[type],
                    settingName = fiveDaysForecast[day].weatherDateTime.toStringFormat(),
                    settingValue = fiveDaysForecast[day].weatherTemp.toString()
                )
            )
            settings.add(
                SettingApiModel(
                    settingType = dashboardSettingTypes[type + 1],
                    settingName = fiveDaysForecast[day].weatherDescription,
                    settingValue = fiveDaysForecast[day].weatherIcon
                )
            )

        }

        return settings
    }

}