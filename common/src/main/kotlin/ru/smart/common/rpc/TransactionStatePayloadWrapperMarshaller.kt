package ru.smart.common.rpc

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.datatype.joda.JodaModule
import com.fasterxml.jackson.module.kotlin.KotlinModule
import io.grpc.Metadata

object TransactionStatePayloadWrapperMarshaller : Metadata.AsciiMarshaller<TransactionStatePayloadWrapper> {

    private val mapper = ObjectMapper().registerModule(KotlinModule()).registerModule(JodaModule())

    override fun toAsciiString(value: TransactionStatePayloadWrapper?): String? {
        if(value == null) {
            return null
        }

        return mapper.writeValueAsString(value)
    }

    override fun parseAsciiString(serialized: String?): TransactionStatePayloadWrapper? {
        if(serialized == null) {
            return null
        }

        return mapper.readValue(serialized, TransactionStatePayloadWrapper::class.java)
    }
}
