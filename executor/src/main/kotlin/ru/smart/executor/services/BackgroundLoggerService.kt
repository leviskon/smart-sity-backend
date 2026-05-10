package ru.smart.executor.services

import org.apache.logging.log4j.LogManager
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.scheduling.annotation.Scheduled
import ru.smart.executor.usecases.dashboard.CreateErrorLogsForInactiveDashboardsUsecase
import java.time.Instant

@Service
class BackgroundLoggerService(
    private val createErrorLogsForInactiveDashboardsUsecase: CreateErrorLogsForInactiveDashboardsUsecase
) {

    private val logger = LogManager.getLogger(this::class.java)
    @Value("\${appsettings.dashboard.inactivity-threshold}")
    private val inactivityThreshold: Long = 10

    @Scheduled(cron = "\${appsettings.dashboard.board-check-interval}")
    fun checkDashboardStatus() {
        val currentTime = Instant.now()
        logger.info("BackgroundLoggerService.checkDashboardStatus executing at scheduled time: $currentTime")
        createErrorLogsForInactiveDashboardsUsecase.execute(inactivityThreshold)
    }
}