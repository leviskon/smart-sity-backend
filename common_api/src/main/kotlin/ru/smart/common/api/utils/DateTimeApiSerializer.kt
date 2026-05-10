package ru.smart.common.api.utils

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import ru.smart.common.api.entities.DateTimeApi
import ru.smart.common.api.entities.toSimpleFormatString

internal object DateTimeApiSerializer : JsonSerializer<DateTimeApi>() {

    override fun serialize(value: DateTimeApi?, gen: JsonGenerator, serializers: SerializerProvider?) {
        val a = when (value) {
            null -> gen.writeNull()
            is DateTimeApi.Input -> error("Could not serialize to api output api input")
            is DateTimeApi.Output -> gen.writeString(value.outputFromBack.toSimpleFormatString())
        }
    }
}
