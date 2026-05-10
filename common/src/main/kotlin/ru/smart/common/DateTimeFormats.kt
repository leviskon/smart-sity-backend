package ru.smart.common

import org.joda.time.format.DateTimeFormat
import org.joda.time.format.DateTimeFormatterBuilder

object DateTimeFormats {

    val localDateTimeFormat = DateTimeFormat.forPattern("yyyy-MM-dd'T'HH:mm:ss")

    val zonedDateTimeFormat = DateTimeFormatterBuilder()
        .appendPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZZ")
        .toFormatter()
        .withOffsetParsed()

    val zonedShortDateTimeFormat = DateTimeFormatterBuilder()
        .appendPattern("yyyy-MM-dd'T'HH:mm:ssZZ")
        .toFormatter()
        .withOffsetParsed()

    val scheduleLocalTimeFormat = DateTimeFormat.forPattern("HH:mm")

    val localDateFormat =  DateTimeFormat.forPattern("yyyy-MM-dd")
    val localTimeFormat =  DateTimeFormat.forPattern("HH:mm:SS")

    val userDateTimeFormat = DateTimeFormat.forPattern("dd-MM-yyyy_HH-mm-ss")
}
