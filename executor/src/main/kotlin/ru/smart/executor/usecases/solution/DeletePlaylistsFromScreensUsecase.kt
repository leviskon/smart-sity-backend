package ru.smart.executor.usecases.solution

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.postgres.repository.SolutionScreenRepository
import ru.smart.executor.entities.request.solution.DeletePlaylistsFromScreensApiRequest
import ru.smart.executor.usecases.user.GetUserFromContextUsecase

@Service
class DeletePlaylistsFromScreensUsecase(
    private val solutionScreenRepository: SolutionScreenRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase,
) {
    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: DeletePlaylistsFromScreensApiRequest) {
        val user = getUserFromContextUsecase.execute()
        logger.info("DeletePlaylistsFromScreensUsecase start executing for request: $request by user: $user")

        val changedSolutionScreens = request.playlistUUIDs
            .takeIf { it.isNotEmpty() }
            ?.let { playlistUUIDs ->
                solutionScreenRepository
                    .findAllByPlaylistUUIDInAndScreenDeletedFalse(playlistUUIDs)
                    .map { screen ->  screen.apply {
                        playlistUUID = null
                        updatedBy = user.userName
                    }}
            } ?: emptyList()

        logger.info("DeletePlaylistsFromScreensUsecase successfully executed for request: $request by user: $user. " +
                "Deleted playlistUUIDs: ${request.playlistUUIDs} from screens: $changedSolutionScreens")
    }
}