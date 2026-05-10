package ru.smart.common.api.utils

import io.grpc.CallOptions
import io.grpc.Channel
import io.grpc.ClientCall
import io.grpc.ClientInterceptor
import io.grpc.ForwardingClientCall
import io.grpc.Metadata
import io.grpc.MethodDescriptor
import ru.smart.common.api.entities.CurrentUser
import ru.smart.common.grpc.gen.Identity
import ru.smart.common.identity.IdentityContext
import ru.smart.common.identity.Initiator
import ru.smart.common.rpc.MetadataConstants
import ru.smart.common.rpc.TransactionStatePayloadWrapper

internal class GRPCMetadataAPIClientInterceptor : ClientInterceptor {

    override fun <ReqT : Any?, RespT : Any?> interceptCall(
        method: MethodDescriptor<ReqT, RespT>,
        callOptions: CallOptions,
        next: Channel
    ): ClientCall<ReqT, RespT> {
        return HeaderAttachingClientCall<ReqT, RespT>(
            delegate = next.newCall(method, callOptions)
        )
    }

    private class HeaderAttachingClientCall<ReqT, RespT>(delegate: ClientCall<ReqT, RespT>) :
        ForwardingClientCall.SimpleForwardingClientCall<ReqT, RespT>(delegate) {

        override fun start(responseListener: Listener<RespT>, headers: Metadata) {
            if (CurrentUser.authenticated()) {
                val currentUserIdentity = CurrentUser.buildIdentity().toInitiator()
                headers.put(
                    MetadataConstants.EXECUTOR_IDENTITY_METADATA_KEY,
                    IdentityContext(
                        originInitiator = currentUserIdentity,
                        efficientInitiator = currentUserIdentity
                    )
                )
            }

            headers.put(
                MetadataConstants.TRANSACTION_EXECUTOR_METADATA_KEY,
                TransactionStatePayloadWrapper(
                    actionInitiator = "PublicAPI",
                    actionStarted = false,
                    transactionStatePayload = null
                )
            )

            super.start(responseListener, headers)
        }
    }

}

fun Identity.toInitiator(): Initiator {
    kotlin.require(!userUUID.isNullOrBlank()) { "user UUID should not be blank" }
    kotlin.require(!groupName.isNullOrBlank()) { "groupName should not be blank" }
    return Initiator(userUUID, groupName)
}