package ru.smart.common

import org.joda.time.DateTimeZone
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

object Timezones {
    val system = DateTimeZone.forID("Asia/Bishkek")
}

class SmartDateTimeUtil {

    companion object {

        val UNKNOWN = "Unknown"

        val SIMPLE_DATE_TIME_FULL_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
        val SIMPLE_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss"
        val SIMPLE_DATE_FORMAT = "yyyy-MM-dd"

        fun getDateFromSimpleFullFormat(dateSimple: String): Date {
            val timeFormat = SimpleDateFormat(SIMPLE_DATE_TIME_FULL_FORMAT)
            return timeFormat.parse(dateSimple)
        }

        fun getDateTimeFromSimpleFormat(dateSimple: String): Date {
            val timeFormat = SimpleDateFormat(SIMPLE_DATE_TIME_FORMAT)
            return timeFormat.parse(dateSimple)
        }

        fun getDateFromSimpleFormat(dateSimple: String): Date {
            val timeFormat = SimpleDateFormat(SIMPLE_DATE_FORMAT)
            return timeFormat.parse(dateSimple)
        }

        fun getStringFromDateTimeSimpleFormat(dateSimple: Date): String {
            val timeFormat = SimpleDateFormat(SIMPLE_DATE_TIME_FORMAT)
            return timeFormat.format(dateSimple)
        }

        fun getCurrentTime(): LocalTime {
            return LocalTime.now(ZoneId.of(Timezones.system.id))
        }

        fun getCurrentDateTimeFullFormatFromTime(time: LocalTime): String {
            val today = LocalDate.now(ZoneId.of(Timezones.system.id))
            val dateTime = LocalDateTime.of(today, time)
            val formatter = DateTimeFormatter.ofPattern(SIMPLE_DATE_TIME_FULL_FORMAT)
            return dateTime.atZone(ZoneId.of(Timezones.system.id)).format(formatter)
        }
    }
}