package ru.smart.common

import ru.smart.common.grpc.gen.FieldValidationDetailMsg

class ExceptionFieldValidationDetail(
    val fieldName: String,
    val message: String
)

fun ExceptionFieldValidationDetail.toMsg(): FieldValidationDetailMsg = FieldValidationDetailMsg.newBuilder()
        .setFieldName(fieldName)
        .setMessage(message)
        .build()

val FieldValidationDetailMsg.value: ExceptionFieldValidationDetail
    get() = ExceptionFieldValidationDetail(fieldName,message)