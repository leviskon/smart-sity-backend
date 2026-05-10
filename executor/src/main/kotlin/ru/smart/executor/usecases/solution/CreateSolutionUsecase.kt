package ru.smart.executor.usecases.solution

import org.apache.logging.log4j.LogManager
import org.joda.time.DateTime
import org.springframework.stereotype.Service
import ru.smart.common.Timezones
import ru.smart.common.api.utils.toTimestampWithoutZone
import ru.smart.executor.dataproviders.postgres.repository.SolutionRepository
import ru.smart.executor.entities.request.solution.CreateSolutionApiRequest
import ru.smart.executor.entities.response.solution.SolutionApiModel
import ru.smart.executor.usecases.user.GetUserFromContextUsecase
import ru.smart.executor.util.convert.toSolution
import ru.smart.executor.util.convert.toSolutionApiModel
import javax.transaction.Transactional

@Service
class CreateSolutionUsecase(
    private val solutionRepository: SolutionRepository,
    private val getUserFromContextUsecase: GetUserFromContextUsecase
) {
    private val logger = LogManager.getLogger(this::class.java)

    @Transactional
    fun execute(request: CreateSolutionApiRequest) : SolutionApiModel {
        logger.info("CreateSolutionUsecase start executing for request $request")
        val userName = getUserFromContextUsecase.execute().userName
        val solution = request.toSolution(userName).markNew()
        solution.updated = DateTime.now(Timezones.system).toTimestampWithoutZone()
        solution.created = DateTime.now(Timezones.system).toTimestampWithoutZone()
        solutionRepository.save(solution)
        val response = solution.toSolutionApiModel()
        logger.info("CreateSolutionUsecase successfully executed for request $request with response $response")
        return response
    }
}