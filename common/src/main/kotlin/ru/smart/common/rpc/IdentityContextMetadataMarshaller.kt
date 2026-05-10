package ru.smart.common.rpc

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.datatype.joda.JodaModule
import com.fasterxml.jackson.module.kotlin.KotlinModule
import io.grpc.Metadata
import ru.smart.common.identity.IdentityContext

object IdentityContextMetadataMarshaller : Metadata.AsciiMarshaller<IdentityContext> {

    private val mapper = ObjectMapper().registerModule(KotlinModule()).registerModule(JodaModule())

    override fun toAsciiString(value: IdentityContext?): String? {
        if (value == null) {
            return null
        }

        return mapper.writeValueAsString(value)
    }

    override fun parseAsciiString(serialized: String?): IdentityContext? {
        if (serialized == null) {
            return null
        }

        return mapper.readValue(serialized, IdentityContext::class.java)
    }
}
