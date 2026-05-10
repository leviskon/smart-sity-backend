package ru.smart.executor.entities

import org.springframework.data.domain.Page
import ru.smart.common.api.entities.PageResponseApiModel

object PageMapper {
    fun <T, R> map(
        page: Page<T>,
        mapper: (T) -> R
    ) : PageResponseApiModel<R> {
        val pageInfo = page.map(mapper)
        return PageResponseApiModel(
            items = pageInfo.content,
            totalSize = pageInfo.totalElements,
            pageCount = pageInfo.totalPages,
            pageSize = pageInfo.size,
            page = pageInfo.number + 1,
        )
    }
}