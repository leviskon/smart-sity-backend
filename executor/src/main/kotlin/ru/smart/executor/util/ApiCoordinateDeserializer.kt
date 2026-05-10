package ru.smart.executor.util

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import com.fasterxml.jackson.databind.JsonNode
import ru.smart.executor.entities.response.content.ApiCoordinates

internal object ApiCoordinateDeserializer : JsonDeserializer<ApiCoordinates>() {

    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): ApiCoordinates {
        val coordinates = p.codec.readTree<JsonNode>(p)

        if (coordinates.isNull) {
            return ApiCoordinates(
                latitude = null,
                longitude = null
            )
        }

        if (coordinates.size() != 2) {
            ctxt.reportInputMismatch<Any>(handledType(), "Invalid coordinates format. Must be array with two elements")
        }

        return ApiCoordinates(
            latitude = coordinates[0].doubleValue(),
            longitude = coordinates[1].doubleValue()
        )
    }
}
