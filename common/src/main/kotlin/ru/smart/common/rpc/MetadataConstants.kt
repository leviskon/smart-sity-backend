package ru.smart.common.rpc

import io.grpc.Context
import io.grpc.Metadata
import ru.smart.common.identity.IdentityContext

object MetadataConstants {

    val EXECUTOR_IDENTITY_METADATA_KEY: Metadata.Key<IdentityContext?> = Metadata.Key.of("executorIdentity", IdentityContextMetadataMarshaller)
    val IDENTITY_CTX_KEY: Context.Key<IdentityContext?> = Context.key("executorIdentity")

    val TRANSACTION_EXECUTOR_METADATA_KEY: Metadata.Key<TransactionStatePayloadWrapper?> = Metadata.Key.of("executorMetadata", TransactionStatePayloadWrapperMarshaller)
    val TRANSACTION_EXECUTOR_CTX_KEY: Context.Key<TransactionStatePayloadWrapper?> = Context.key("executorMetadata")

    val TRANSACTION_WRITER_METADATA_KEY: Metadata.Key<WriterTransactionContext?> = Metadata.Key.of("transactionWriterMetadata", WriterTransactionMetadataMarshaller)
    val TRANSACTION_WRITER_CTX_KEY: Context.Key<WriterTransactionContext?> = Context.key("transactionWriterMetadata")

    val TRANSACTION_EXECUTOR_PARENT_TRANSACTION_METADATA_KEY: Metadata.Key<ParentTransactionContext?> = Metadata.Key.of("executorDependentMetadata", ParentTransactionMetadataMarshaller)
    val TRANSACTION_EXECUTOR_PARENT_TRANSACTION_CTX_KEY: Context.Key<ParentTransactionContext?> = Context.key("executorDependentMetadata")

    val WRITER_SERVICE_NAME_METATADATA_KEY: Metadata.Key<String?> = Metadata.Key.of("writerServiceName", Metadata.ASCII_STRING_MARSHALLER)
}
