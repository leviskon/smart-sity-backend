package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.smart.executor.dataproviders.postgres.entities.SmartScreenWidget
import java.util.UUID

interface ScreenWidgetRepository : JpaRepository<SmartScreenWidget, UUID> {
    fun findAllByScreenUUIDIn(screenUUIDs: Set<UUID>): List<SmartScreenWidget>

    fun findAllByScreenUUIDInOrScreenWidgetUUIDIn(
        screenUUIDs: Set<UUID>, screenWidgetUUIDs: Set<UUID>
    ): List<SmartScreenWidget>
}