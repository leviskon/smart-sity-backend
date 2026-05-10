package ru.smart.common.entities

enum class ParamDataTypeEnum(val code: String, val description: String) {
    S_STRING("string","строка"),
    S_NUMBER("number","число"),          //BigDecimal
    S_INTEGER("integer","целое число"),
    S_DATE("date","дата"),
    S_DATETIME("datetime","дата и время"),
    S_BOOLEAN("boolean", "логический")
}