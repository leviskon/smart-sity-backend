package ru.smart.executor.domain.common.valueObjects

import ru.smart.common.errors.ErrorCode
import ru.smart.common.errors.Errors
import ru.smart.common.domain.dataproviders.postgres.entities.Messages
import ru.smart.common.api.entities.ApiModelConstants
import ru.smart.common.api.utils.toLocalDate
import java.time.LocalDate
import javax.persistence.Column
import javax.persistence.Embeddable

//TODO разобраться почему open и можно ли обойти
@Embeddable
open class DateRange {

    @Column(name = "start_date")
    var startDate: LocalDate? = null

    @Column(name = "end_date")
    var endDate: LocalDate? = null

    constructor()

    constructor(startDate: LocalDate?, endDate: LocalDate?) {
        this.startDate = startDate
        this.endDate = endDate
    }

    companion object {
        fun create(start: String?, end: String?): Result<DateRange> {
            val convertedStart = try { start?.toLocalDate(ApiModelConstants.DATE_ISO_FORMAT) }
            catch (e: Exception) {
                return Errors.get(ErrorCode.BAD_REQUEST, Messages.DateRange.INVALID_DATE_FORMAT, start ?: "")
            }

            val convertedEnd = try { end?.toLocalDate(ApiModelConstants.DATE_ISO_FORMAT) }
            catch (e: Exception) {
                return Errors.get(ErrorCode.BAD_REQUEST, Messages.DateRange.INVALID_DATE_FORMAT, end ?: "")
            }

            if (convertedStart != null && convertedEnd != null && convertedEnd.isAfter(convertedStart)) {
                return Errors.get(ErrorCode.BAD_REQUEST, Messages.DateRange.INVALID_DATE_RANGE)
            }

            return Result.success(DateRange(convertedStart, convertedEnd))
        }

        fun empty(): DateRange = DateRange(null, null)
    }
}
