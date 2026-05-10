package ru.smart.executor.dataproviders.postgres.spec.solution

import ru.smart.executor.dataproviders.postgres.entities.SmartSolution
import ru.smart.executor.domain.common.spec.likeIgnoreCase
import ru.smart.executor.domain.common.spec.notDeleted

object SolutionSpecs {
    fun notDeleted() = notDeleted<SmartSolution>("solutionDeleted")
    fun hasCodeLike(search: String?) = likeIgnoreCase<SmartSolution>("solutionCode", search)
}