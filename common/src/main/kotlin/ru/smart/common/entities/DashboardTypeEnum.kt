package ru.smart.common.entities

enum class DashboardTypeEnum(val value: String) {
    PETROL_STATION("384 х 1152"),
    PETROL_STATION_DOUBLE("768 х 1152"),
    PARTNER_NEFT_STATION("384 х 1152"),
    PARTNER_NEFT_STATION_DOUBLE("768 х 1152"),
    ROAD_LITTLE("192 х 512"),
    ROAD_BIG("256 х 640"),
    SOUTHERN_HIGHWAY("320 х 1152"),
    MULTI_BOARD("Мультиборд");

    companion object {
        fun getScreensaverVideoDashboardTypes(): Set<DashboardTypeEnum> {
            return setOf(
                PETROL_STATION,
                PETROL_STATION_DOUBLE,
                PARTNER_NEFT_STATION,
                PARTNER_NEFT_STATION_DOUBLE,
            )
        }

        fun getDashboardTypeTitle(type: DashboardTypeEnum) : String {
            return dashboardTypeNames[type] ?: "Unknown"
        }

        private val dashboardTypeNames: Map<DashboardTypeEnum, String> = mapOf(
            PETROL_STATION to "АЗС БП",
            PETROL_STATION_DOUBLE to "АЗС БП Двухсторонний",
            PARTNER_NEFT_STATION to "АЗС ПН",
            PARTNER_NEFT_STATION_DOUBLE to "АЗС ПН Двухсторонний",
            ROAD_LITTLE to "Дорожный маленький",
            ROAD_BIG to "Дорожный большой",
            SOUTHERN_HIGHWAY to "Южная магистраль",
            MULTI_BOARD to "Мультиборд",
        )
    }
}