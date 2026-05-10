package ru.smart.common.api.utils

import org.joda.time.DateTime
import org.joda.time.DateTimeZone
import ru.smart.common.SmartDateTimeUtil.Companion.SIMPLE_DATE_FORMAT
import ru.smart.common.Timezones
import ru.smart.common.api.entities.ApiModelConstants
import java.sql.Timestamp
import java.text.SimpleDateFormat
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.*

fun Timestamp.toDateTime(zone: DateTimeZone): DateTime = DateTime(this.time).withZone(zone)

fun Timestamp.toSystemDateTime(): DateTime = DateTime(this.time).withZone(Timezones.system)

fun DateTime.withSystemZone(): DateTime = this.withZone(Timezones.system)

fun DateTime.toTimestampWithoutZone() = Timestamp(this.millis)

fun org.joda.time.LocalDateTime.toTimestamp(zone: DateTimeZone) = toDateTime(zone).toTimestampWithoutZone()

fun LocalDateTime.toStringFormat() : String {
    return this.format(DateTimeFormatter.ofPattern(ApiModelConstants.DATE_FORMAT, Locale("ru")))
}

fun String.toLocalDate(pattern: String = ApiModelConstants.DATE_ISO_FORMAT): LocalDate {
    val formatter = DateTimeFormatter.ofPattern(pattern)
    return LocalDate.parse(this, formatter)
}

fun String.toLocalDateWithTimezone(pattern: String = ApiModelConstants.DATE_ISO_FORMAT, timezone: String): LocalDate {
    val formatter = DateTimeFormatter.ofPattern(pattern)
    val timeFormat = SimpleDateFormat(SIMPLE_DATE_FORMAT)
    formatter.parse(pattern)
    return LocalDate.parse(this, formatter)
}

fun String.toLocalDateOrNull(pattern: String): LocalDate? {
    return runCatching {
        val formatter = DateTimeFormatter.ofPattern(pattern)
        LocalDate.parse(this, formatter)
    }.getOrNull()
}

fun LocalDateTime.toTimestamp() : Timestamp {
    return Timestamp.valueOf(this)
}

fun Date.toDateResponseString(): String {
    return SimpleDateFormat(ApiModelConstants.DATE_FORMAT).format(this)
}

fun Timestamp.toLocalDateTimeString(pattern: String = ApiModelConstants.DATE_TIME_FORMAT) : String {
    val formatter = DateTimeFormatter.ofPattern(pattern)
    return this.toLocalDateTime().format(formatter).toString()
}

fun LocalDate.toStartTimestamp() : Timestamp {
    return Timestamp.valueOf(this.atStartOfDay())
}

fun LocalDate.toEndTimestamp(): Timestamp {
    val localDateTime = this.atTime(LocalTime.of(23, 59, 59))
    return Timestamp.valueOf(localDateTime)
}

fun String.toLocalTime() = LocalTime.parse(this)
