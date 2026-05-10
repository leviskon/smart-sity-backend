package ru.smart.executor.util.page

import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import ru.smart.executor.entities.request.PageRequestApiModel
import ru.smart.common.api.entities.PageResponseApiModel

internal fun PageRequestApiModel.getPageRequest(
    allowedFields: Set<String>,
    finalSortField: String? = null,
): PageRequest {
    val primarySort = when {
        sortBy.isNullOrBlank() -> Sort.unsorted()
        sortOrder?.lowercase() == "desc" && allowedFields.contains(sortBy) -> Sort.by(sortBy).descending()
        allowedFields.contains(sortBy) -> Sort.by(sortBy).ascending()
        else -> Sort.unsorted()
    }

    val finalSort = if (finalSortField != null) primarySort.and(Sort.by(finalSortField).ascending()) else primarySort
    return PageRequest.of(page - 1, pageSize, finalSort)
}

internal fun<T, T1> Page<T>.getPageResponseApiModel(items: List<T1>) = PageResponseApiModel(
    items = items,
    totalSize = totalElements,
    pageSize = size,
    pageCount = totalPages,
    page = number + 1,
)