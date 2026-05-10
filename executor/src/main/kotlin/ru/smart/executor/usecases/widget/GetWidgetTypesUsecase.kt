package ru.smart.executor.usecases.widget

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.entities.DashboardWidgetType
import ru.smart.common.api.entities.EnumApiModel

@Service
class GetWidgetTypesUsecase {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : List<EnumApiModel<DashboardWidgetType>> {
        logger.info("GetDashboardWidgetTypesUsecase executing to get all dashboard widgets enum")

        return DashboardWidgetType.values().map {
            EnumApiModel(
                key = it,
                value = it.value
            )
        }
    }

}