package ru.smart.executor.util.date

import org.joda.time.DateTime
import ru.smart.common.Timezones
import ru.smart.common.api.entities.ApiModelConstants
import java.sql.Timestamp
import java.text.SimpleDateFormat
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.*

internal fun LocalDateTime.toStringFormat() : String {
    return this.format(DateTimeFormatter.ofPattern(ApiModelConstants.DATE_FORMAT, Locale("ru")))
}

@Deprecated("")
internal fun String.toLocalDate(pattern: String = ApiModelConstants.DATE_ISO_FORMAT): LocalDate {
    val formatter = DateTimeFormatter.ofPattern(pattern)
    return LocalDate.parse(this, formatter)
}

fun String.toLocalDateOrNull(pattern: String): LocalDate? {
    return runCatching {
        val formatter = DateTimeFormatter.ofPattern(pattern)
        LocalDate.parse(this, formatter)
    }.getOrNull()
}

internal fun LocalDateTime.toTimestamp() : Timestamp {
    return Timestamp.valueOf(this)
}

internal fun Date.toDateResponseString(): String {
    return SimpleDateFormat(ApiModelConstants.DATE_FORMAT).format(this)
}

internal fun Timestamp.toLocalDateTimeString(pattern: String = ApiModelConstants.DATE_TIME_FORMAT) : String {
    val formatter = DateTimeFormatter.ofPattern(pattern)
    return this.toLocalDateTime().format(formatter).toString()
}

internal fun LocalDate.toStartTimestamp() : Timestamp {
    return Timestamp.valueOf(this.atStartOfDay())
}

internal fun LocalDate.toEndTimestamp(): Timestamp {
    val localDateTime = this.atTime(LocalTime.of(23, 59, 59))
    return Timestamp.valueOf(localDateTime)
}

internal fun Timestamp?.toLocalString(): String {
    return DateTime(this).withZone(Timezones.system).toString()
}

internal fun Instant?.toLocalString(): String {
    return DateTime(this).withZone(Timezones.system).toString()
}
