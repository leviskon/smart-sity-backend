package ru.smart.executor.dataproviders.postgres.builders.solution.draft

import ru.smart.executor.dataproviders.postgres.entities.SmartScreenWidget
import ru.smart.executor.dataproviders.postgres.repository.ScreenWidgetRepository
import java.util.UUID

class WidgetBuilder private constructor(
    val changed: Boolean,
    val changedScreenUUIDs: Set<UUID>,
    val widgetsUUIDsToDelete: Set<UUID>,
    val newScreensWidgets: List<SmartScreenWidget>,
    val screensWidgetsMap: Map<UUID, List<SmartScreenWidget>>,
) {
    companion object {
        fun builder(userName: String) = InnerBuilder(userName)

        class InnerBuilder(
            private val userName: String,
            private var anyUpdated: Boolean = false,
            private var affectedScreenUUIDs: Set<UUID> = setOf(),
            private var widgetsUUIDsToDelete: Set<UUID> = setOf(),
            private val changedScreenUUIDs: MutableSet<UUID> = mutableSetOf(),
            private var existingScreensWidgetsMap: Map<UUID, SmartScreenWidget> = mapOf(),
            private val newScreensWidgets: MutableList<SmartScreenWidget> = mutableListOf(),
            private val updatedScreensWidgetsMap: MutableMap<UUID, MutableList<SmartScreenWidget>> = mutableMapOf(),
        ) {
            private lateinit var screenWidgetRepository: ScreenWidgetRepository

            fun setScreenWidgetRepository(screenWidgetRepository: ScreenWidgetRepository) = apply {
                this.screenWidgetRepository = screenWidgetRepository
            }

            fun setAffectedScreenUUIDs(affectedScreenUUIDs: Set<UUID>) = apply {
                this.affectedScreenUUIDs = affectedScreenUUIDs
            }

            fun updatedScreensWidgets(incomingScreensWidgets: List<SmartScreenWidget>) = apply {
                val incomingScreenUUIDs = mutableSetOf<UUID>().apply {
                    addAll(affectedScreenUUIDs)
                    incomingScreensWidgets.forEach { add(it.screenUUID) }
                }
                val incomingWidgetUUIDs = incomingScreensWidgets.map { it.screenWidgetUUID }.toSet()
                existingScreensWidgetsMap = findScreensWidgets(incomingScreenUUIDs, incomingWidgetUUIDs)
                upsertScreensWidgets(incomingScreensWidgets, existingScreensWidgetsMap)
                widgetsUUIDsToDelete = existingScreensWidgetsMap.keys - incomingWidgetUUIDs
            }

            fun build() : WidgetBuilder {
                if (newScreensWidgets.isNotEmpty()) anyUpdated = true

                if (widgetsUUIDsToDelete.isNotEmpty()) {
                    changedScreenUUIDs += widgetsUUIDsToDelete.mapNotNull { widgetUUID ->
                        existingScreensWidgetsMap[widgetUUID]?.screenUUID
                    }
                    anyUpdated = true
                }

                return WidgetBuilder(
                    anyUpdated,
                    changedScreenUUIDs,
                    widgetsUUIDsToDelete,
                    newScreensWidgets,
                    updatedScreensWidgetsMap,
                )
            }

            private fun findScreensWidgets(
                screenUUIDs: Set<UUID>,
                widgetUUIDs: Set<UUID>
            ): Map<UUID, SmartScreenWidget> {
                if (screenUUIDs.isEmpty()) return mapOf()

                return screenWidgetRepository
                    .findAllByScreenUUIDInOrScreenWidgetUUIDIn(screenUUIDs, widgetUUIDs)
                    .associateBy { it.screenWidgetUUID }
            }

            private fun upsertScreensWidgets(
                screensWidgets: List<SmartScreenWidget>,
                existingScreensWidgets: Map<UUID, SmartScreenWidget>,
            ) {
                screensWidgets.forEach { screenWidget ->
                    val existScreenWidget = existingScreensWidgets[screenWidget.screenWidgetUUID]
                    when (existScreenWidget) {
                        null -> createWidget(screenWidget)
                        else -> updateWidget(existScreenWidget, screenWidget)
                    }
                }
            }

            private fun createWidget(screenWidget: SmartScreenWidget) {
                screenWidget.screenWidgetUUID = UUID.randomUUID()
                screenWidget.markNew()
                newScreensWidgets.add(screenWidget)
                changedScreenUUIDs.add(screenWidget.screenUUID)
                updatedScreensWidgetsMap
                    .getOrPut(screenWidget.screenUUID) { mutableListOf() }
                    .add(screenWidget)
            }

            private fun updateWidget(
                existScreenWidget: SmartScreenWidget,
                screenWidget: SmartScreenWidget
            ) {
                var isChanged = false

                if (existScreenWidget.widgetPayload != screenWidget.widgetPayload) {
                    isChanged = true
                    existScreenWidget.widgetPayload = screenWidget.widgetPayload
                }

                if (existScreenWidget.screenUUID != screenWidget.screenUUID) {
                    isChanged = true
                    existScreenWidget.screenUUID = screenWidget.screenUUID
                }

                if (isChanged) {
                    existScreenWidget.updatedBy = userName
                    anyUpdated = true
                    changedScreenUUIDs.add(existScreenWidget.screenUUID)
                }

                updatedScreensWidgetsMap
                    .getOrPut(existScreenWidget.screenUUID) { mutableListOf() }
                    .add(existScreenWidget)
            }
        }
    }
}