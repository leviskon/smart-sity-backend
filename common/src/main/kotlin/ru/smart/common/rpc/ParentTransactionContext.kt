package ru.smart.common.rpc

data class ParentTransactionContext(
    val transactionUUID: String,
    val parentTransactionUUID: String
)
