package ru.smart.common.api.entities

import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import org.joda.time.DateTime
import org.joda.time.LocalDateTime
import org.joda.time.format.DateTimeFormatterBuilder
//import ru.smart.common.LocalDateTime
//import ru.smart.common.NullOptionalMsg
import ru.smart.common.api.utils.DateTimeApiDeserializer
import ru.smart.common.api.utils.DateTimeApiSerializer
//import ru.smart.common.grpc.gen.DateTimeMsg
//import ru.smart.common.grpc.gen.OptionalDateTimeMsg
//import ru.smart.common.toMsg
//import ru.smart.common.value
//import ru.smart.common.toOptionalMsg

@JsonSerialize(using = DateTimeApiSerializer::class)
@JsonDeserialize(using = DateTimeApiDeserializer::class)
sealed class DateTimeApi {

    class Input(val inputFromFront: LocalDateTime) : DateTimeApi()

    class Output(val outputFromBack: DateTime) : DateTimeApi()
}

//fun DateTimeApi.toMsg() = when (this) {
//    is DateTimeApi.Input -> inputFromFront.toMsg()
//    is DateTimeApi.Output -> error("Could not serialize to GRPC output api model")
//}
//
//fun DateTimeApi?.toMsg() = when (this) {
//    null -> NullOptionalMsg.LocalDateTime
//    is DateTimeApi.Input -> inputFromFront.toOptionalMsg()
//    is DateTimeApi.Output -> error("Could not serialize to GRPC output api model")
//}

fun DateTime?.toApi() = this?.let { DateTimeApi.Output(this) }

fun DateTime.toSimpleFormatString(): String {

    val frontOutputDateTimeFormat = DateTimeFormatterBuilder()
        .appendPattern("yyyy-MM-dd HH:mm:ss")
        .toFormatter()
        .withOffsetParsed()

    return this.toString(
        frontOutputDateTimeFormat
    )
}

//fun DateTime.toSimpleDateFormatString(): String {
//
//    val frontOutputDateTimeFormat = DateTimeFormatterBuilder()
//        .appendPattern("yyyy-MM-dd")
//        .toFormatter()
//        .withOffsetParsed()
//
//    return this.toString(
//        frontOutputDateTimeFormat
//    )
//}

//fun DateTime.toSimpleTimeFormatString(): String {
//
//    val frontOutputDateTimeFormat = DateTimeFormatterBuilder()
//        .appendPattern("HH:mm:ss")
//        .toFormatter()
//        .withOffsetParsed()
//
//    return this.toString(
//        frontOutputDateTimeFormat
//    )
//}

//fun DateTimeMsg.toApi() = DateTimeApi.Output(this.value)
//
//fun OptionalDateTimeMsg.toApi() = this.value.toApi()


