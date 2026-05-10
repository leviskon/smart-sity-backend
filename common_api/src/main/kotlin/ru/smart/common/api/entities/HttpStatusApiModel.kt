package ru.smart.common.api.entities

data class HttpStatusApiModel(
    val status: Int
) {
    override fun toString(): String {
        return "HttpStatusApiModel(status=$status)"
    }
}
