package ru.smart.filestorage.dataproviders.grpc

import org.springframework.stereotype.Service
import org.springframework.context.annotation.ComponentScan
import ru.smart.common.grpc.gen.UserResponseMsg
import ru.smart.common.grpc.gen.UuidRequestMsg
import ru.smart.common.rpc.GrpcClient
import ru.smart.common.rpc.MobileChannel
import ru.smart.executor.grpc.gen.IdentifierServiceGrpc
import java.util.*

@Service
@GrpcClient
@ComponentScan(basePackages = arrayOf("ru.smart.common"))
class IdentifierGRPCClient(
    channel: MobileChannel.Identifier
) {

    private val identifierService = IdentifierServiceGrpc.newBlockingStub(channel.grpcChannel)

    fun getUserByUUID(userUUID: String): UserResponseMsg {
        val request = UuidRequestMsg
            .newBuilder()
            .setUuid(userUUID)
            .build()
        return identifierService.getUserByUUID(request)
    }

}

