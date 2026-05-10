package ru.smart.executor.dataproviders.postgres.builders.solution.draft

import org.joda.time.DateTime
import ru.smart.executor.dataproviders.postgres.entities.SmartScreenWidget
import ru.smart.executor.dataproviders.postgres.entities.SmartSolutionScreen
import ru.smart.executor.dataproviders.postgres.repository.SolutionScreenRepository
import ru.smart.common.Timezones
import ru.smart.common.api.utils.toTimestampWithoutZone
import java.util.UUID

class ScreenBuilder private constructor(
    val changed: Boolean,
    val affectedScreenUUIDs: Set<UUID>,
    val screenUUIDsToDelete: Set<UUID>,
    val newScreensMap: Map<UUID, SmartSolutionScreen>,
    val solutionScreensMap: Map<UUID, SmartSolutionScreen>,
) {
    companion object {
        fun builder(userName: String) = InnerBuilder(userName)

        class InnerBuilder(
            private val userName: String,
            private var anyUpdated: Boolean = false,
            private var screenUUIDsToDelete: Set<UUID> = setOf(),
            private val affectedScreenUUIDs: MutableSet<UUID> = mutableSetOf(),
            private val newScreensMap: MutableMap<UUID, SmartSolutionScreen> = hashMapOf(),
            private val updatedScreensMap: MutableMap<UUID, SmartSolutionScreen> = hashMapOf(),
        ) {
            private lateinit var solutionUUID: UUID
            private lateinit var solutionScreenRepository: SolutionScreenRepository

            fun setSolutionUUID(solutionUUID: UUID) = apply {
                this.solutionUUID = solutionUUID
            }

            fun setSolutionScreenRepository(solutionScreenRepository: SolutionScreenRepository) = apply {
                this.solutionScreenRepository = solutionScreenRepository
            }

            fun updateSolutionScreens(
                incomingScreens: List<SmartSolutionScreen>,
                incomingScreenWidgets: List<SmartScreenWidget>,
            ) = apply {
                val incomingScreenUUIDs = incomingScreens.map { it.screenUUID }.toSet()
                val incomingScreensWidgetsMap = incomingScreenWidgets.groupBy { it.screenUUID }
                val existingSolutionScreensMap = findSolutionScreens(solutionUUID, incomingScreenUUIDs)
                upsertScreens(incomingScreens, existingSolutionScreensMap, incomingScreensWidgetsMap)
                screenUUIDsToDelete = existingSolutionScreensMap.keys - incomingScreenUUIDs
            }

            fun build() : ScreenBuilder {
                if (screenUUIDsToDelete.isNotEmpty()) {
                    anyUpdated = true
                    affectedScreenUUIDs.addAll(screenUUIDsToDelete)
                }

                if (newScreensMap.isNotEmpty()) anyUpdated = true

                return ScreenBuilder(
                    anyUpdated,
                    affectedScreenUUIDs,
                    screenUUIDsToDelete,
                    newScreensMap,
                    updatedScreensMap,
                )
            }

            private fun findSolutionScreens(
                solutionUUID: UUID,
                screenUUIDs: Set<UUID>
            ) : Map<UUID, SmartSolutionScreen> {
                return solutionScreenRepository
                    .findAllBySolutionUUIDOrScreenUUIDs(solutionUUID, screenUUIDs)
                    .associateBy { it.screenUUID }
            }

            private fun upsertScreens(
                uniqueIncomingScreens: List<SmartSolutionScreen>,
                existingSolutionScreens: Map<UUID, SmartSolutionScreen>,
                screensWidgetsMap: Map<UUID, List<SmartScreenWidget>>
            ) {
                uniqueIncomingScreens.forEach { screen ->
                    val screenWidgets = screensWidgetsMap[screen.screenUUID] ?: emptyList()
                    val activeSolutionScreen = getActiveScreenOrNull(screen.screenUUID, existingSolutionScreens)
                    when(activeSolutionScreen) {
                        null -> createScreen(screen, screenWidgets)
                        else -> updateScreen(activeSolutionScreen, screen)
                    }
                }
            }

            private fun createScreen(
                screen: SmartSolutionScreen,
                screenWidgets: List<SmartScreenWidget>
            ) {
                screen.screenUUID = UUID.randomUUID()
                screen.created = DateTime.now(Timezones.system).toTimestampWithoutZone()
                screen.updated = DateTime.now(Timezones.system).toTimestampWithoutZone()
                screen.markNew()
                screenWidgets.forEach { it.screenUUID = screen.screenUUID }
                newScreensMap[screen.screenUUID] = screen
                updatedScreensMap[screen.screenUUID] = screen
            }

            private fun updateScreen(
                existingScreen: SmartSolutionScreen,
                screen: SmartSolutionScreen
            ) {
                var isChanged = false

                if (screen.screenX != existingScreen.screenX) {
                    isChanged = true
                    existingScreen.screenX = screen.screenX
                }

                if (screen.screenY != existingScreen.screenY) {
                    isChanged = true
                    existingScreen.screenY = screen.screenY
                }

                if (screen.screenHeight != existingScreen.screenHeight) {
                    isChanged = true
                    existingScreen.screenHeight = screen.screenHeight
                }

                if (screen.screenWidth != existingScreen.screenWidth) {
                    isChanged = true
                    existingScreen.screenWidth = screen.screenWidth
                }

                if (screen.screenName != existingScreen.screenName) {
                    isChanged = true
                    existingScreen.screenName = screen.screenName
                }
                if (screen.screenPayload != existingScreen.screenPayload) {
                    isChanged = true
                    existingScreen.screenPayload = screen.screenPayload
                }

                if (screen.solutionUUID != existingScreen.solutionUUID) {
                    isChanged = true
                    existingScreen.solutionUUID = screen.solutionUUID
                }

                if (screen.playlistUUID != existingScreen.playlistUUID) {
                    isChanged = true
                    existingScreen.playlistUUID = screen.playlistUUID
                }

                if (isChanged) {
                    existingScreen.updatedBy = userName
                    anyUpdated = true
                }
                affectedScreenUUIDs.add(existingScreen.screenUUID)
                updatedScreensMap[existingScreen.screenUUID] = existingScreen
            }

            private fun getActiveScreenOrNull(
                screenUUID: UUID,
                existingSolutionScreens: Map<UUID, SmartSolutionScreen>
            ): SmartSolutionScreen? {
                val existingScreen = existingSolutionScreens[screenUUID]
                if (existingScreen == null || existingScreen.screenDeleted) return null
                return existingScreen
            }
        }
    }
}