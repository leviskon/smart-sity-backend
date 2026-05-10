package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.CrudRepository
import ru.smart.common.entities.DashboardSettingTypeEnum
import ru.smart.executor.dataproviders.postgres.entities.SmartSetting
import java.util.Optional
import java.util.UUID

interface SettingRepository : CrudRepository<SmartSetting, UUID> {

    @Query("""
        SELECT s.*
        FROM smart_dashboard_settings s
        LEFT JOIN smart_dashboards d ON s.dashboard_uuid = d.dashboard_uuid
        WHERE d.dashboard_deleted = false 
        AND s.setting_uuid = :settingUUID
    """, nativeQuery = true)
    fun findBySettingUUIDAndDashboardDeletedFalse(settingUUID: UUID) : Optional<SmartSetting>

    @Query("""
        SELECT s
        FROM SmartSetting s
        LEFT JOIN SmartDashboard d ON s.dashboardUUID = d.dashboardUUID
        WHERE d.dashboardDeleted = false
        AND s.dashboardUUID = :dashboardUUID
    """)
    fun findAllByDashboardUUIDAndDashboardDeletedFalse(dashboardUUID: UUID): List<SmartSetting>

    fun findAllByDashboardUUID(dashboardUUID: UUID) : List<SmartSetting>

    fun existsByDashboardUUIDAndSettingType(
        dashboardUUID: UUID,
        settingType: DashboardSettingTypeEnum) : Boolean

    fun findAllByDashboardUUIDAndSettingTypeIn(
        dashboardUUID: UUID,
        settingTypes: List<DashboardSettingTypeEnum>
    ) : List<SmartSetting>

    @Query("""
        SELECT CASE WHEN COUNT(s) > 0 THEN TRUE ELSE FALSE END
        FROM SmartSetting s
        LEFT JOIN SmartDashboard d ON s.dashboardUUID = d.dashboardUUID
        LEFT JOIN SmartUser u ON d.dashboardUserUUID = u.userUUID
        WHERE d.dashboardDeleted = false
        AND u.userBlocked = false
        AND u.userDeleted = false
        AND u.clientUUID IS NOT NULL 
        AND s.settingUUID = :settingUUID
        AND COALESCE(:clientUUID, null) IS NOT NULL 
        AND u.clientUUID = :clientUUID
    """)
    fun isUserSetting(settingUUID: UUID, clientUUID: UUID?) : Boolean

}