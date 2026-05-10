package ru.smart.executor.usecases.dashboard

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.common.entities.DashboardLogEventTypeEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartDashboardLog
import ru.smart.executor.dataproviders.postgres.repository.DashboardLogRepository
import java.sql.Timestamp
import java.time.Instant
import java.time.temporal.ChronoUnit

@Service
class CreateErrorLogsForInactiveDashboardsUsecase(
    private val dashboardLogRepository: DashboardLogRepository,
) {

    private val logger = LogManager.getLogger(this::class.java)

    fun execute(inactivityThreshold: Long) {
        logger.info("CreateErrorLogsForInactiveDashboardsUsecase executing with inactivity threshold param: $inactivityThreshold minutes")
        val thresholdTime = Timestamp.from(Instant.now().minus(inactivityThreshold, ChronoUnit.MINUTES))
        val dashboardLogs = dashboardLogRepository.findLatestNonErrorLogsOlderThan(thresholdTime)

        val errorDashboardLogs = dashboardLogs.map { dashboardLog ->
            SmartDashboardLog(
                dashboardUUID = dashboardLog.dashboardUUID,
                logEventType = DashboardLogEventTypeEnum.ERROR,
                logPayload = "System log: Board inactive for more than $inactivityThreshold minutes. Last log created at ${dashboardLog.logCreated}"
            )
        }

        val createErrorLogs = dashboardLogRepository.saveAll(errorDashboardLogs)
        logger.info("System dashboard log error created for dashboards: $createErrorLogs, count: ${createErrorLogs.count()}")
    }
}