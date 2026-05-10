package ru.smart.common.rpc

import io.grpc.ClientInterceptor
import io.grpc.ManagedChannel
import io.grpc.ManagedChannelBuilder
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

sealed class MobileChannel(
    protected val host: String,
    protected val port: Int,
    private val interceptors: List<ClientInterceptor>
) {

    private companion object {
        const val MAX_INBOUND_MESSAGE_SIZE = 100_000_000
        const val MAX_INBOUND_METADATA_SIZE = 65_536
    }

    val grpcChannel: ManagedChannel
        get() = ManagedChannelBuilder
            .forAddress(host, port)
            .maxInboundMessageSize(MAX_INBOUND_MESSAGE_SIZE)
            .maxInboundMetadataSize(MAX_INBOUND_METADATA_SIZE)
            .intercept(interceptors)
            .usePlaintext()
            .build()

    @Lazy
    @Component
    class Identifier(
        @Value("\${grpc.executor-host}") host: String,
        @Value("\${grpc.executor-port}") port: Int,
        interceptors: List<ClientInterceptor> = emptyList()
    ) : MobileChannel(host, port, interceptors)

    @Lazy
    @Component
    class FileStorage(
        @Value("\${grpc.file-storage-host}") host: String,
        @Value("\${grpc.file-storage-port}") port: Int,
        interceptors: List<ClientInterceptor> = emptyList()
    ) : MobileChannel(host, port, interceptors)

}