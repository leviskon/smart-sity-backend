package ru.smart.executor.usecases.content

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.entities.ContentCategoryEnum
import ru.smart.common.api.entities.EnumApiModel

// TODO: Unit tests have to be done
@Service
class GetContentCategoriesUsecase {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute() : List<EnumApiModel<ContentCategoryEnum>> {
        logger.info("GetContentCategoriesUsecase executing to get all content category enum")

        return ContentCategoryEnum.values().map {
            EnumApiModel(
                key = it,
                value = it.value
            )
        }
    }

}