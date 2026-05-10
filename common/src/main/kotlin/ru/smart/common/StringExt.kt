package ru.smart.common

inline fun <R> String.ifNotEmpty(defaultValue: (String) -> R?): R? =
    if (isNotEmpty()) defaultValue(this) else null

inline fun <R> String.ifNotBlank(defaultValue: (String) -> R?): R? =
    if (isNotBlank()) defaultValue(this) else null

fun String?.isNotNullOrBlank() = !isNullOrBlank()

fun String.ifNotBlankOrNull(): String? =
    if (isNotBlank()) this else null

fun String.ifNotEmptyOrNull(): String? =
    if (isNotEmpty()) this else null
