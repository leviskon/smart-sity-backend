package ru.smart.executor.usecases.solution

import org.apache.logging.log4j.LogManager
import org.springframework.stereotype.Service
import ru.smart.executor.dataproviders.postgres.entities.SmartSolution
import ru.smart.executor.dataproviders.postgres.repository.SolutionRepository
import ru.smart.executor.dataproviders.postgres.spec.solution.SolutionSpecs
import ru.smart.executor.domain.common.spec.SpecBuilder
import ru.smart.executor.entities.PageMapper
import ru.smart.executor.entities.PageableBuilder
import ru.smart.executor.entities.request.solution.SolutionPageApiRequest
import ru.smart.common.api.entities.PageResponseApiModel
import ru.smart.executor.entities.response.solution.SolutionApiModel
import ru.smart.executor.util.convert.toSolutionApiModel

@Service
class GetSolutionsUsecase(
    private val solutionRepository: SolutionRepository
) {
    private val logger = LogManager.getLogger(this::class.java)

    fun execute(request: SolutionPageApiRequest) : PageResponseApiModel<SolutionApiModel> {
        logger.info("GetSolutionsUsecase start executing for request $request")

        val spec = SpecBuilder.init<SmartSolution>()
            .and(SolutionSpecs.notDeleted())
            .and(SolutionSpecs.hasCodeLike(request.search))
            .build()

        val page = PageableBuilder(SmartSolution::class)
            .setPageRequest(request)
            .setFinalField("solutionUUID")
            .build()
            .let { pageable ->
                solutionRepository
                    .findAll(spec, pageable)
                    .let { page -> PageMapper.map(page) { it.toSolutionApiModel() }}
            }

        logger.info("GetSolutionsUsecase successfully executed for request: $request with response: $page")
        return page
    }
}