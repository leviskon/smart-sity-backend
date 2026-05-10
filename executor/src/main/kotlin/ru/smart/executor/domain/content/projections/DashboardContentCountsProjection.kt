package ru.smart.executor.domain.content.projections

interface DashboardContentCountsProjection {
    fun getActiveCount(): Int?
    fun getWarningCount(): Int?
    fun getWaitingCount(): Int?
}