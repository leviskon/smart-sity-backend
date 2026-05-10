package ru.smart.executor.domain.common.spec

import org.springframework.data.jpa.domain.Specification

fun <T, V> equalIfNotNull(fieldName: String, value: V?): Specification<T>? {
    return value?.let {
        Specification { root, _, cb -> cb.equal(root.get<V>(fieldName), it) }
    }
}

fun <T, V> inList(field: String, values: Collection<V>?): Specification<T>? {
    return values
        ?.takeIf { it.isNotEmpty() }
        ?.let { nonEmptyValues ->
            Specification { root, _, cb ->
                root.get<V>(field).`in`(nonEmptyValues)
            }
        }
}

fun <T, D : Comparable<D>> between(
    field: String,
    from: D?,
    to: D?
): Specification<T>? {
    return when {
        from != null && to != null -> Specification { root, _, cb -> cb.between(root.get(field), from, to) }
        from != null -> Specification { root, _, cb -> cb.greaterThanOrEqualTo(root.get(field), from) }
        to != null -> Specification { root, _, cb -> cb.lessThanOrEqualTo(root.get(field), to) }
        else -> null
    }
}

fun <T> likeIgnoreCase(
    field: String,
    value: String?,
    matchMode: MatchMode = MatchMode.CONTAINS
): Specification<T>? {
    return value?.trim()?.takeIf { it.isNotEmpty() }?.let { pattern ->
        Specification { root, _, cb ->
            val expr = cb.lower(root.get(field))
            val formattedPattern = when (matchMode) {
                MatchMode.CONTAINS -> "%${pattern.lowercase()}%"
                MatchMode.STARTS_WITH -> "${pattern.lowercase()}%"
                MatchMode.ENDS_WITH -> "%${pattern.lowercase()}"
                MatchMode.EXACT -> pattern.lowercase()
            }
            cb.like(expr, formattedPattern)
        }
    }
}

enum class MatchMode {
    CONTAINS, STARTS_WITH, ENDS_WITH, EXACT
}

fun <T> notDeleted(field: String): Specification<T> =
    Specification { root, _, cb -> cb.isFalse(root.get(field)) }

fun <T> deletedOnly(field: String): Specification<T> =
    Specification { root, _, cb -> cb.isTrue(root.get(field)) }