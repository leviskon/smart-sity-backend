package ru.smart.common.api.utils

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import com.fasterxml.jackson.databind.JsonNode
import org.joda.time.format.DateTimeFormatterBuilder
import ru.smart.common.api.entities.DateTimeApi

internal object DateTimeApiDeserializer : JsonDeserializer<DateTimeApi>() {
    private val frontInputLocalDateTimeFormat = DateTimeFormatterBuilder()
        .appendPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")
        .toFormatter()

    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): DateTimeApi? {

        val dateTime = p.codec.readTree<JsonNode>(p)

        if (dateTime.isNull) {
            return null
        } else {
            if (!dateTime.isTextual) {
                ctxt.reportInputMismatch<Any>(handledType(), "DateTime should be text field")
            }
            val localDateTime = try {
                if (dateTime.isTextual) {
                    frontInputLocalDateTimeFormat.parseLocalDateTime(dateTime.textValue())
                } else {
                    ctxt.reportInputMismatch<Any>(handledType(), "DateTime should be text field")
                    null
                }
            } catch (e: IllegalArgumentException) {
                ctxt.reportInputMismatch<Any>(handledType(), "DateTime format is not yyyy-MM-dd'T'HH:mm:ss.SSS")
                null
            }

            return DateTimeApi.Input(localDateTime ?: error("reportInputMismatch has not thrown exception"))
        }
    }
}
