package ru.smart.common.identity

data class IdentityContext(
    val originInitiator: Initiator,
    val efficientInitiator: Initiator
)
