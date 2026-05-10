package ru.smart.common.rpc

import ru.smart.common.ExecutedStep
import ru.smart.common.identity.Initiator

data class WriterTransactionContext(
    val transactionUUID: String,
    val step: ExecutedStep,
    val initiator: Initiator
)
