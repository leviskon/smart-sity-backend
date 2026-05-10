package ru.smart.executor.domain.common.spec

import org.springframework.data.jpa.domain.Specification

class SpecBuilder<T> private constructor(
    private var spec: Specification<T>? = null
) {
    companion object {
        fun <T> init(): SpecBuilder<T> = SpecBuilder()
    }

    fun and(next: Specification<T>?) : SpecBuilder<T> {
        if (next == null) return this
        spec = spec?.and(next) ?: next
        return this
    }

    fun or(next: Specification<T>?): SpecBuilder<T> {
        if (next == null) return this
        spec = spec?.or(next) ?: next
        return this
    }

    fun build() : Specification<T>? = spec
}