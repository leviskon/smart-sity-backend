package ru.smart.common.rpc

data class TransactionStatePayloadWrapper (
    val actionInitiator: String,
    val actionStarted: Boolean,
    val transactionStatePayload: String?
)
