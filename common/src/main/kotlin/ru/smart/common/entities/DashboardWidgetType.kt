package ru.smart.common.entities

enum class DashboardWidgetType(val value: String) {

    CURRENCY("Обмен валют"),
    WEATHER_TODAY_SMALL("Погода сегодня - маленький виджет"),
    WEATHER_TOMORROW_SMALL("Погода сегодня - маленький виджет"),
    WEATHER_FUTURE_BIG("Погода на три дня большай виджет"),
    ZNAK_60("Знак 60"),
    ZNAK_BUS_STOP("Знак остановки"),
    ZNAK_CONTROL("Знак контроль скорости"),
    ZNAK_ATTENTION("Знак внимание"),
    CLOCK("Часы - маленькие"),
    TIME_BIG("Часы - большие"),
    TRAFFIC("Траффик"),
    TIME_TO_EAT_SMALL("Время обедать"),
    FLIGHTS_DEPARTURE("Рейсы - вылет"),
    FLIGHTS_ARRIVAL("Рейсы - прилет"),
}
