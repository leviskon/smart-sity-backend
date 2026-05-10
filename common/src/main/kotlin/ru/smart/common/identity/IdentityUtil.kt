package ru.smart.common.identity

import io.grpc.Context
import ru.smart.common.rpc.MetadataConstants

object IdentityUtil {

    fun getOriginInitiator(): Initiator {
        val identityContext = MetadataConstants.IDENTITY_CTX_KEY.get()
            ?: throw RuntimeException("No identity found")

        return identityContext.originInitiator
    }

    fun getEfficientInitiator(): Initiator {
        return getContext().efficientInitiator
    }

    fun <T> withInitiator(initiator: Initiator, action: () -> T): T {
        return Context.current().withValue(
            MetadataConstants.IDENTITY_CTX_KEY, IdentityContext(initiator, initiator)
        ).call(action)
    }

    fun <T> withSystemInitiator(action: () -> T): T {
        return withInitiator(Initiator.SYSTEM, action)
    }

    private fun getContext(): IdentityContext {
        return MetadataConstants.IDENTITY_CTX_KEY.get()
            ?: //throw RuntimeException("No identity found")
            // TODO если вызов не через GRPC то инициатор не заполняется
            // Эту ситуацию надо подправить, а пока ставим SYSTEM
            IdentityContext(Initiator.SYSTEM, Initiator.SYSTEM)


    }
}
