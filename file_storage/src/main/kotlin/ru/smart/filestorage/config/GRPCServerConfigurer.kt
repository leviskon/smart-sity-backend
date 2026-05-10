package ru.smart.filestorage.config

import io.grpc.ServerBuilder
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder
import org.lognet.springboot.grpc.GRpcServerBuilderConfigurer
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import org.springframework.stereotype.Component

@Component
class GRPCServerConfigurer : GRpcServerBuilderConfigurer() {

    @Value("\${grpc.worker-pool.is-enabled}")
    private val isEnabled: Boolean = false

    @Value("\${grpc.worker-pool.min-threads}")
    private val minThreads: Int = 8

    @Value("\${grpc.worker-pool.max-threads}")
    private val maxThreads: Int = 32

    @Value("\${grpc.worker-pool.queue-size}")
    private val queueSize: Int = 200

    override fun configure(serverBuilder: ServerBuilder<*>) {
        if(isEnabled) {
            val executor = ThreadPoolTaskExecutor()
            executor.corePoolSize = minThreads
            executor.maxPoolSize = maxThreads
            executor.setQueueCapacity(queueSize)
            executor.setThreadNamePrefix("custom-grpc-")
            executor.initialize()

            serverBuilder.executor(executor)
        }

        (serverBuilder as NettyServerBuilder)
                .maxInboundMessageSize(100_000_000)
                .maxInboundMetadataSize(65_536)
    }
}