package ru.smart.common.entities

enum class DashboardSettingTypeEnum {

    PRICE_100,
    PRICE_95,
    PRICE_92,
    PRICE_SUPER_92,
    PRICE_DT,
    PRICE_GAS,
    CURRENCY_USD,
    CURRENCY_EUR,
    CURRENCY_RUB,
    CURRENCY_KZT,
    WEATHER_TODAY_VALUE,
    WEATHER_TODAY_ICON,
    WEATHER_TOMORROW_VALUE,
    WEATHER_TOMORROW_ICON,
    WEATHER_TOMORROW_NEXT_VALUE,
    WEATHER_TOMORROW_NEXT_ICON,
    WEATHER_TOMORROW_NEXT_NEXT_VALUE,
    WEATHER_TOMORROW_NEXT_NEXT_ICON,
    WEATHER_TOMORROW_NEXT_NEXT_NEXT_VALUE,
    WEATHER_TOMORROW_NEXT_NEXT_NEXT_ICON,
    WEATHER_TODAY_MIN_VALUE,
    WEATHER_TODAY_MAX_VALUE,
    WEATHER_TOMORROW_MIN_VALUE,
    WEATHER_TOMORROW_MAX_VALUE,
    STREET_1_RUS,
    STREET_1_KG,
    STREET_1_DIRECTION,
    STREET_2_RUS,
    STREET_2_KG,
    STREET_2_DIRECTION,
    PETROL_STATION_VIDEO,
    SCHEDULE_DARK;

    companion object {
        fun getOrderedWeatherTypes(): List<DashboardSettingTypeEnum> {
            return listOf(
                WEATHER_TODAY_VALUE,
                WEATHER_TODAY_ICON,
                WEATHER_TOMORROW_VALUE,
                WEATHER_TOMORROW_ICON,
                WEATHER_TOMORROW_NEXT_VALUE,
                WEATHER_TOMORROW_NEXT_ICON,
                WEATHER_TOMORROW_NEXT_NEXT_NEXT_VALUE,
                WEATHER_TOMORROW_NEXT_NEXT_NEXT_ICON
            )
        }

        fun getGazSettingTypes() : List<DashboardSettingTypeEnum> =
            listOf(
                PRICE_100,
                PRICE_95,
                PRICE_92,
                PRICE_SUPER_92,
                PRICE_DT,
                PRICE_GAS,
            )
    }

}