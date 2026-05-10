package ru.smart.executor.dataproviders.postgres.builders.solution.draft

import com.fasterxml.jackson.databind.JsonNode
import org.joda.time.DateTime
import ru.smart.common.SmartNotFoundException
import ru.smart.common.Timezones
import ru.smart.common.TranslationService
import ru.smart.common.api.utils.toTimestampWithoutZone
import ru.smart.executor.dataproviders.postgres.entities.SmartScreenWidget
import ru.smart.executor.dataproviders.postgres.entities.SmartSolution
import ru.smart.executor.dataproviders.postgres.entities.SmartSolutionScreen
import ru.smart.executor.dataproviders.postgres.repository.ScreenWidgetRepository
import ru.smart.executor.dataproviders.postgres.repository.SolutionRepository
import ru.smart.executor.dataproviders.postgres.repository.SolutionScreenRepository
import ru.smart.executor.entities.request.solution.UpdateSolutionApiRequest
import ru.smart.executor.util.convert.toScreenWidget
import ru.smart.executor.util.convert.toSolution
import ru.smart.executor.util.convert.toSolutionScreen
import java.util.UUID

class SolutionUpdateAggregateBuilder private constructor(
    val solution: SmartSolution,
    val solutionScreens: Map<UUID, SmartSolutionScreen> = mapOf(),
    val screensWidgetsMap: Map<UUID, List<SmartScreenWidget>> = mapOf()
) {
    companion object {
        fun builder(userName: String) = InnerBuilder(userName)

        class InnerBuilder(
            private val userName: String,
            private var isChanged: Boolean = false,
        ) {
            private lateinit var solutionUUID: UUID
            private lateinit var solution: SmartSolution
            private lateinit var translationService: TranslationService
            private lateinit var solutionRepository: SolutionRepository
            private lateinit var solutionScreenRepository: SolutionScreenRepository
            private lateinit var screenWidgetRepository: ScreenWidgetRepository
            private lateinit var screenBuilder: ScreenBuilder
            private lateinit var widgetBuilder: WidgetBuilder
            private var incomingScreens: MutableList<SmartSolutionScreen> = mutableListOf()
            private var incomingScreensWidgets: MutableList<SmartScreenWidget> = mutableListOf()

            fun setTranslationService(translationService: TranslationService) = apply {
                this.translationService = translationService
            }

            fun setSolutionRepository(solutionRepository: SolutionRepository) = apply {
                this.solutionRepository = solutionRepository
            }

            fun setSolutionScreenRepository(solutionScreenRepository: SolutionScreenRepository) = apply {
                this.solutionScreenRepository = solutionScreenRepository
            }

            fun setScreenWidgetRepository(screenWidgetRepository: ScreenWidgetRepository) = apply {
                this.screenWidgetRepository = screenWidgetRepository
            }

            fun setSolution(solutionUUID: UUID) = apply {
                this.solutionUUID = solutionUUID
                this.solution = solutionRepository
                    .findBySolutionUUIDAndSolutionDeletedFalse(solutionUUID)
                    .orElseThrow { SmartNotFoundException(translationService.translate("validation.solution.not.found")) }
            }

            fun updateSolution(request: UpdateSolutionApiRequest) = apply {
                val incomingSolution = request.toSolution(userName)
                initScreensAndWidgets(request)
                upsertSolutionScreensWidgets()
                updateSolution(incomingSolution)
            }

            fun build() : SolutionUpdateAggregateBuilder {
                updateSolutionVersion()
                saveChanges()

                return SolutionUpdateAggregateBuilder(
                    solution = solution,
                    solutionScreens = screenBuilder.solutionScreensMap,
                    screensWidgetsMap = widgetBuilder.screensWidgetsMap,
                )
            }

            private fun upsertSolutionScreensWidgets() = apply {
                screenBuilder = upsertScreens(incomingScreens, incomingScreensWidgets)
                widgetBuilder = upsertWidgets(incomingScreensWidgets, screenBuilder.affectedScreenUUIDs)
                updateScreensMetadata(widgetBuilder.changedScreenUUIDs, screenBuilder.solutionScreensMap)
            }

            private fun saveChanges() {
                if (widgetBuilder.widgetsUUIDsToDelete.isNotEmpty())
                    screenWidgetRepository.deleteAllByIdInBatch(widgetBuilder.widgetsUUIDsToDelete)

                if (screenBuilder.screenUUIDsToDelete.isNotEmpty())
                    solutionScreenRepository.softDeleteAllByScreenUUIDIn(screenBuilder.screenUUIDsToDelete)

                if (screenBuilder.newScreensMap.isNotEmpty())
                    solutionScreenRepository.saveAll(screenBuilder.newScreensMap.values)

                if (widgetBuilder.newScreensWidgets.isNotEmpty())
                    screenWidgetRepository.saveAll(widgetBuilder.newScreensWidgets)
            }

            private fun updateSolutionVersion() {
                val hasAggregateChanged = isChanged || screenBuilder.changed || widgetBuilder.changed

                if (hasAggregateChanged) {
                    solution.solutionPublished = false
                    solution.updatedBy = userName
                    solution.solutionVersion++
                    solution.updated = DateTime.now(Timezones.system).toTimestampWithoutZone()
                }
            }

            private fun initScreensAndWidgets(request: UpdateSolutionApiRequest) {
                request.solutionScreens.forEach { screenRequest ->
                    val solutionScreen = screenRequest.toSolutionScreen(solution.solutionUUID, userName)
                    incomingScreens.add(solutionScreen)
                    screenRequest.screenWidgets.forEach { widgetRequest ->
                        val screenWidget = widgetRequest.toScreenWidget(solutionScreen.screenUUID, userName)
                        incomingScreensWidgets.add(screenWidget)
                    }
                }
            }

            private fun updateScreensMetadata(
                changedScreenUUIDs: Set<UUID>,
                updatedSolutionScreensMap: Map<UUID, SmartSolutionScreen>
            ) {
                changedScreenUUIDs.forEach { screenUUID ->
                    updatedSolutionScreensMap[screenUUID]?.let { screen ->
                        screen.updatedBy = userName
                        screen.updated = DateTime.now(Timezones.system).toTimestampWithoutZone()
                    }
                }
            }

            private fun upsertWidgets(
                incomingScreensWidgets: List<SmartScreenWidget>,
                affectedScreenUUIDs: Set<UUID>,
            ): WidgetBuilder {
                return WidgetBuilder
                    .builder(userName)
                    .setScreenWidgetRepository(screenWidgetRepository)
                    .setAffectedScreenUUIDs(affectedScreenUUIDs)
                    .updatedScreensWidgets(incomingScreensWidgets)
                    .build()
            }

            private fun upsertScreens(
                incomingScreens: List<SmartSolutionScreen>,
                incomingScreensWidgets: List<SmartScreenWidget>
            ) : ScreenBuilder {
                return ScreenBuilder
                    .builder(userName)
                    .setSolutionUUID(solutionUUID)
                    .setSolutionScreenRepository(solutionScreenRepository)
                    .updateSolutionScreens(incomingScreens, incomingScreensWidgets)
                    .build()
            }

            private fun updateSolution(incomingSolution: SmartSolution) {
                updateSolutionCode(incomingSolution.solutionCode)
                updateSolutionName(incomingSolution.solutionName)
                updateSolutionWidth(incomingSolution.solutionWidth)
                updateSolutionHeight(incomingSolution.solutionHeight)
                updateSolutionPayload(incomingSolution.solutionPayload)
            }

            private fun updateSolutionCode(solutionCode: String) = apply {
                if (solutionCode != solution.solutionCode) {
                    isChanged = true
                    solution.solutionCode = solutionCode
                }
            }

            private fun updateSolutionName(solutionName: String) = apply {
                if (solutionName != solution.solutionName) {
                    isChanged = true
                    solution.solutionName = solutionName
                }
            }

            private fun updateSolutionWidth(width: Int) = apply {
                if (width !=solution.solutionWidth) {
                    isChanged = true
                    solution.solutionWidth = width
                }
            }

            private fun updateSolutionHeight(height: Int) = apply {
                if (height !=solution.solutionHeight) {
                    isChanged = true
                    solution.solutionHeight = height
                }
            }

            private fun updateSolutionPayload(solutionPayload: JsonNode?) = apply {
                if (solutionPayload != solution.solutionPayload) {
                    isChanged = true
                    solution.solutionPayload = solutionPayload
                }
            }
        }
    }
}