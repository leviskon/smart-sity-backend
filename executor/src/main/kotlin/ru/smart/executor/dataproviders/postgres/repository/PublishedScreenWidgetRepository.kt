package ru.smart.executor.dataproviders.postgres.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.smart.executor.dataproviders.postgres.entities.SmartPublishedScreenWidget
import java.util.UUID

interface PublishedScreenWidgetRepository : JpaRepository<SmartPublishedScreenWidget, UUID> {
    fun findAllByScreenUUIDIn(screenUUIDs: List<UUID>): List<SmartPublishedScreenWidget>
}