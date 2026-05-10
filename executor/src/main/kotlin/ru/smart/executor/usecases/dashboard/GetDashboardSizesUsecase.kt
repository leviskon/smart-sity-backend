package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.entities.DashboardTypeEnum
import ru.smart.common.api.entities.EnumApiModel
import ru.smart.common.api.entities.ExtendedEnumApiModel

@Service
class GetDashboardSizesUsecase {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : List<ExtendedEnumApiModel<DashboardTypeEnum>> {
        logger.info("GetDashboardSizesUsecase executing to get DashboardTypeEnum")

        return DashboardTypeEnum.values().map {
            val enumApiModel = EnumApiModel(key = it, value = it.value)
            ExtendedEnumApiModel(
                enum = enumApiModel,
                title = DashboardTypeEnum.getDashboardTypeTitle(it),
            )
        }
    }
}
