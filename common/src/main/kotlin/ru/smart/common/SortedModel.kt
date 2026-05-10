package ru.smart.common

import ru.smart.common.grpc.gen.SortModel

data class SortedModel(
    val count: Int,
    val field: String,
    val type: Type
) {

    constructor(count: Int, field: String, type: String) : this(
        count = count,
        field = field,
        type = Type.valueOf(type.toUpperCase())
    )

    fun toMsg(): SortModel =
        SortModel.newBuilder()
            .setCount(count)
            .setField(field)
            .setType(type.name)
            .build()

    enum class Type {
        ASC, DESC
    }
}

fun List<SortModel>.toSortedModelList() = map {
    SortedModel(
        count = it.count,
        field = it.field,
        type = it.type
    )
}

fun List<SortedModel>.toSortModelList() = map { it.toMsg() }
