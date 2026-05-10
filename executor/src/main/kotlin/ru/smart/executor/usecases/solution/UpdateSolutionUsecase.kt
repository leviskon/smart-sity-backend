package ru.smart.executor.usecases.solution

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.smart.common.SmartNotFoundException
import ru.smart.common.TranslationService
import ru.smart.common.UUIDUtil.toUUID
import ru.smart.executor.dataproviders.postgres.repository.ScreenWidgetRepository
import ru.smart.executor.dataproviders.postgres.repository.SolutionRepository
import ru.smart.executor.dataproviders.postgres.repository.SolutionScreenRepository
import ru.smart.executor.dataproviders.postgres.builders.solution.draft.SolutionUpdateAggregateBuilder
import ru.smart.executor.dataproviders.postgres.repository.PlaylistRepository
import ru.smart.executor.entities.request.solution.UpdateSolutionApiRequest
import ru.smart.executor.entities.response.solution.SolutionDetailApiModel
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toSolutionDetailApiModel
import ru.smart.executor.util.validation.RequestValidator
import java.util.UUID

@Service
class UpdateSolutionUsecase(
    private val solutionRepository: SolutionRepository,
    private val solutionScreenRepository: SolutionScreenRepository,
    private val screenWidgetRepository: ScreenWidgetRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
    private val translationService: TranslationService,
    private val playlistRepository: PlaylistRepository,
    private val validator: RequestValidator
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(
        solutionUUID: String,
        request: UpdateSolutionApiRequest
    ) : SolutionDetailApiModel {
        logger.info("UpdateSolutionUsecase start executing for solutionUUID: $solutionUUID with request: $request")
        val userName = getUserFromContextUsecase.execute().userName
        validator.validate(request)
        val playlistUUIDs = request.solutionScreens.mapNotNull { it.playlistUUID?.toUUID() }
        checkPlaylistsExists(playlistUUIDs)
        val result = SolutionUpdateAggregateBuilder
            .builder(userName)
            .setTranslationService(translationService)
            .setSolutionRepository(solutionRepository)
            .setSolutionScreenRepository(solutionScreenRepository)
            .setScreenWidgetRepository(screenWidgetRepository)
            .setSolution(solutionUUID.toUUID())
            .updateSolution(request)
            .build()
        val solutionResponse = result.toSolutionDetailApiModel()
        logger.info("UpdateSolutionUsecase successfully executed for solutionUUID: $solutionUUID")
        return solutionResponse
    }

    private fun checkPlaylistsExists(playlistUUIDs: List<UUID>) {
         playlistUUIDs
            .toSet()
            .takeIf { it.isNotEmpty() }
            ?.let { playlistUUIDs ->
                val foundPlaylists = playlistRepository
                    .findAllByPlaylistUUIDIsInAndPlaylistDeletedFalse(playlistUUIDs)
                    .map { it.playlistUUID }
                    .toSet()

                val missingPlaylists = playlistUUIDs - foundPlaylists

                if (missingPlaylists.isNotEmpty())
                    throw SmartNotFoundException(translationService.translate("validation.playlist.not.found.by.uuids", missingPlaylists))
            }
    }
}

