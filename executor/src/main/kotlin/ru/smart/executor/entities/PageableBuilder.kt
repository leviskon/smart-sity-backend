package ru.smart.executor.entities

import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import ru.smart.executor.entities.request.PageRequestApiModel
import kotlin.reflect.KClass
import kotlin.reflect.full.memberProperties

class PageableBuilder<T : Any>(
    private val entityClass: KClass<T>
) {

    private var page: Int = 1
    private var pageSize: Int = 10
    private var sortBy: String? = null
    private var sortOrder: String? = null
    private var defaultSortField: String? = null
    private var finalSortField: String? = null

    fun setPageRequest(pageModel: PageRequestApiModel) : PageableBuilder<T> {
        page(pageModel.page)
        pageSize(pageModel.pageSize)
        sortBy(pageModel.sortBy)
        sortOrder(pageModel.sortOrder)
        return this
    }

    /**
     * Устанавливаем дефолтное поле сортировки
     */
    fun setDefaultField(defaultSortField: String): PageableBuilder<T> {
        if (isPropertyAllowed(defaultSortField)) {
            this.defaultSortField = defaultSortField
        }

        return this
    }

    /**
     * Устанавливаем дополнительное поле сортировки
     */
    fun setFinalField(finalSortField: String): PageableBuilder<T> {
        if (isPropertyAllowed(finalSortField)) {
            this.finalSortField = finalSortField
        }

        return this
    }

    /**
     * Строим итоговый Pageable
     */
    fun build(): Pageable {
        val sort = getSortFromRequest(sortBy, sortOrder)
        return PageRequest.of(page - 1, pageSize, sort)
    }

    /**
     * Создание Sort из строки, содержащей поле и направление.
     * Пример: sortBy = "loggerActionDate", sortOrder = "desc"
     */
    private fun getSortFromRequest(sortBy: String?, sortOrder: String?): Sort {
        if (sortBy == null && defaultSortField == null) {
            return Sort.unsorted()
        }

        val field = sortBy ?: defaultSortField

        val direction = when {
            sortOrder.equals("desc", ignoreCase = true) -> Sort.Direction.DESC
            sortOrder.equals("asc", ignoreCase = true) -> Sort.Direction.ASC
            else -> Sort.Direction.DESC
        }

        val sort = if (isPropertyAllowed(field!!)) {
            Sort.by(direction, field)
        } else {
            Sort.unsorted()
        }

        return if (finalSortField != null) {
            sort.and(Sort.by(Sort.Direction.ASC, finalSortField))
        } else {
            sort
        }
    }

    /**
     * Проверка существования поля в сущности.
     */
    private fun isPropertyAllowed(property: String): Boolean {
        return entityClass.memberProperties.any { it.name == property }
    }

    private fun page(page: Int) {
        this.page = when {
            page <= 0 -> 1
            else -> page
        }
    }

    private fun pageSize(pageSize: Int) {
        this.pageSize = when {
            pageSize <= 0 -> 10
            else -> pageSize
        }
    }

    /**
     * Устанавливаем параметры сортировки
     */
    private fun sortBy(sortBy: String?) {
        this.sortBy = sortBy
    }

    private fun sortOrder(sortOrder: String?) {
        this.sortOrder = sortOrder
    }
}