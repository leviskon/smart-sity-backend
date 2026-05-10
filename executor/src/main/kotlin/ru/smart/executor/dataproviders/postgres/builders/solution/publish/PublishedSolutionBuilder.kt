package ru.smart.executor.dataproviders.postgres.builders.solution.publish

import org.joda.time.DateTime
import ru.smart.common.SmartNotFoundException
import ru.smart.common.Timezones
import ru.smart.common.TranslationService
import ru.smart.common.api.utils.toTimestampWithoutZone
import ru.smart.executor.dataproviders.postgres.entities.SmartPublishedScreenWidget
import ru.smart.executor.dataproviders.postgres.entities.SmartPublishedSolution
import ru.smart.executor.dataproviders.postgres.entities.SmartPublishedSolutionScreen
import ru.smart.executor.dataproviders.postgres.entities.SmartScreenWidget
import ru.smart.executor.dataproviders.postgres.entities.SmartSolution
import ru.smart.executor.dataproviders.postgres.entities.SmartSolutionScreen
import ru.smart.executor.dataproviders.postgres.repository.PublishedScreenWidgetRepository
import ru.smart.executor.dataproviders.postgres.repository.PublishedSolutionRepository
import ru.smart.executor.dataproviders.postgres.repository.PublishedSolutionScreenRepository
import ru.smart.executor.domain.dashboard.entities.SmartDashboard
import ru.smart.executor.util.convert.toPublishedScreenWidget
import ru.smart.executor.util.convert.toPublishedSolution
import ru.smart.executor.util.convert.toPublishedSolutionScreen
import java.util.UUID
import kotlin.collections.Map

data class PublishedSolutionBuilder(
    val publishedSolution: SmartPublishedSolution,
    val publishedScreensMap: Map<UUID, SmartPublishedSolutionScreen> = mapOf(),
    val publishedScreensWidgetsMap: Map<UUID, List<SmartPublishedScreenWidget>> = mapOf()
) {
    companion object {
        fun builder(
            userName: String,
            translationService: TranslationService
        ) = InnerBuilder(userName, translationService)

        class InnerBuilder(
            private val userName: String,
            private val translationService: TranslationService,
            private val publishedScreensMap: MutableMap<UUID, SmartPublishedSolutionScreen> = hashMapOf(),
            private val publishedScreensWidgetsMap: MutableMap<UUID, List<SmartPublishedScreenWidget>> = hashMapOf()
        ) {
            private lateinit var publishedSolutionRepository: PublishedSolutionRepository
            private lateinit var publishedSolutionScreenRepository: PublishedSolutionScreenRepository
            private lateinit var publishedScreenWidgetRepository: PublishedScreenWidgetRepository
            private lateinit var publishedSolution: SmartPublishedSolution

            fun setSolutionRepository(publishedSolutionRepository: PublishedSolutionRepository) = apply {
                this.publishedSolutionRepository = publishedSolutionRepository
            }

            fun setScreenRepository(publishedSolutionScreenRepository: PublishedSolutionScreenRepository) = apply {
                this.publishedSolutionScreenRepository = publishedSolutionScreenRepository
            }

            fun setWidgetRepository(publishedScreenWidgetRepository: PublishedScreenWidgetRepository) = apply {
                this.publishedScreenWidgetRepository = publishedScreenWidgetRepository
            }

            fun createSolution(solutionDraft: SmartSolution) = apply {
                publishedSolution = solutionDraft.toPublishedSolution(userName).markNew()
                solutionDraft.publishedSolutionUUID = publishedSolution.solutionUUID
                solutionDraft.solutionPublished = true
                solutionDraft.updatedBy = userName
                solutionDraft.updated = DateTime.now(Timezones.system).toTimestampWithoutZone()
            }

            fun setDashboards(dashboards: List<SmartDashboard>) = apply {
                dashboards.forEach {
                    it.publishedSolutionUUID = publishedSolution.solutionUUID
                    it.updatedBy = userName
                    it.updated = DateTime.now(Timezones.system).toTimestampWithoutZone()
                }
            }

            fun createScreensWidgets(
                solutionScreensDraft: List<SmartSolutionScreen>,
                screensWidgetsDraft: List<SmartScreenWidget>
            ) = apply {
                val screensWidgetsDraftMap = screensWidgetsDraft.groupBy { it.screenUUID }

                solutionScreensDraft.forEach { solutionScreenDraft ->
                    val screenWidgetsDraft = screensWidgetsDraftMap[solutionScreenDraft.screenUUID] ?: emptyList()
                    val playlistUUID = solutionScreenDraft.playlistUUID
                        ?: throw SmartNotFoundException(
                            translationService.translate("validation.solution.playlist.not.found", solutionScreenDraft.screenUUID))

                    val newPublishedScreen = solutionScreenDraft
                        .toPublishedSolutionScreen(publishedSolution.solutionUUID, playlistUUID, userName).markNew()

                    val newPublishedWidgets = screenWidgetsDraft.map { screenWidgetDraft ->
                        screenWidgetDraft
                            .toPublishedScreenWidget(newPublishedScreen.screenUUID, userName).markNew()
                    }

                    publishedScreensMap[solutionScreenDraft.screenUUID] = newPublishedScreen
                    publishedScreensWidgetsMap[solutionScreenDraft.screenUUID] = newPublishedWidgets
                }
            }

            fun build(): PublishedSolutionBuilder {
                publishedSolutionRepository.save(publishedSolution)

                if (publishedScreensMap.isNotEmpty())
                    publishedSolutionScreenRepository.saveAll(publishedScreensMap.values)

                if (publishedScreensWidgetsMap.isNotEmpty())
                    publishedScreenWidgetRepository.saveAll(publishedScreensWidgetsMap.values.flatten())

                return PublishedSolutionBuilder(
                    publishedSolution = publishedSolution,
                    publishedScreensMap = publishedScreensMap,
                    publishedScreensWidgetsMap = publishedScreensWidgetsMap
                )
            }
        }
    }
}