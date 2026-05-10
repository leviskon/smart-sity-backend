package ru.smart.executor.domain.dashboard.projections

interface DashboardCountsProjection {

    fun getDashboardActiveCount(): Int?

    fun getDashboardWarnCount(): Int?

}