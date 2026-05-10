package ru.smart.common.domain.dataproviders.postgres

import ru.smart.common.SortedModel
import javax.persistence.criteria.CriteriaBuilder
import javax.persistence.criteria.Expression
import javax.persistence.criteria.Order
import javax.persistence.criteria.Path
import javax.persistence.criteria.Predicate
import kotlin.reflect.KProperty

inline operator fun <X, reified Y> Path<X>.get(prop: KProperty<Y>): Path<Y> = get<Y>(prop.name)

fun CriteriaBuilder.sort(ex: Expression<*>, type: SortedModel.Type): Order =
    when (type) {
        SortedModel.Type.ASC -> asc(ex)
        SortedModel.Type.DESC -> desc(ex)
    }

fun CriteriaBuilder.likeInLowerCase(ex: Expression<String>, pattern: String, contains: Boolean = true): Predicate {
    var lowerCasePattern = pattern.toLowerCase()

    if (contains) {
        lowerCasePattern = "%$lowerCasePattern%"
    }

    return like(lower(ex), lowerCasePattern)
}

sealed class PredicateUnionType {

    fun apply(criteriaBuilder: CriteriaBuilder, predicates: List<Predicate>): Predicate? {
        if (predicates.isEmpty()) {
            return null
        }
        return applyNotEmptyPredicates(criteriaBuilder, predicates)
    }

    protected abstract fun applyNotEmptyPredicates(
        criteriaBuilder: CriteriaBuilder,
        predicates: List<Predicate>
    ): Predicate

    object And : PredicateUnionType() {

        override fun applyNotEmptyPredicates(criteriaBuilder: CriteriaBuilder, predicates: List<Predicate>): Predicate {
            return criteriaBuilder.and(*predicates.toTypedArray())
        }
    }

    object Or : PredicateUnionType() {

        override fun applyNotEmptyPredicates(criteriaBuilder: CriteriaBuilder, predicates: List<Predicate>): Predicate {
            return criteriaBuilder.or(*predicates.toTypedArray())
        }
    }

    class Custom(private val predicateUnion: (CriteriaBuilder, List<Predicate>) -> Predicate) : PredicateUnionType() {

        override fun applyNotEmptyPredicates(criteriaBuilder: CriteriaBuilder, predicates: List<Predicate>): Predicate {
            return predicateUnion(criteriaBuilder, predicates)
        }
    }
}

fun CriteriaBuilder.statusOrderExpression(field: Path<String>): Expression<Any> {
    return selectCase<Any>()
        .`when`(equal(field, literal("ACTIVE")), 1) // Активна
        .`when`(equal(field, literal("BLOCKED")), 2) // Заблокирована
        .otherwise(3)

}

