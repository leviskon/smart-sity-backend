package ru.smart.executor.util


import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializerProvider
import ru.smart.executor.entities.response.content.ApiCoordinates

internal object ApiCoordinateSerializer : JsonSerializer<ApiCoordinates>() {

    override fun serialize(value: ApiCoordinates?, gen: JsonGenerator, serializers: SerializerProvider?) {
        gen.writeStartArray()
        if (value == null || value.latitude == null || value.longitude == null) {
            gen.writeNull()
            gen.writeNull()
        } else {
            gen.writeNumber(value.latitude)
            gen.writeNumber(value.longitude)
        }
        gen.writeEndArray()
    }

}
