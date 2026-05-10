package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.entities.response.MainPageApiModel
import ru.smart.executor.usecases.GetMainPageUsecase

@Service
class MainPageService(
    private val getMainPageUsecase: GetMainPageUsecase,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun getMainPage() : MainPageApiModel {
        logger.info("MainPageService execute GetMainPageUsecase")
        return getMainPageUsecase.execute()
    }

}