package ru.smart.common

import ru.smart.common.grpc.gen.CauseInfoMsg

class CauseInfo(
    val exceptionClassName: String,
    val message: String,
    val stackTrace: List<String>,
    val outerCause: CauseInfo? = null
)

private fun convert(causeInfo: CauseInfo): CauseInfoMsg {
    return CauseInfoMsg.newBuilder().apply {
        exceptionClassName = causeInfo.exceptionClassName
        message = causeInfo.message
        addAllStackTrace(causeInfo.stackTrace)
        if (causeInfo.outerCause != null) {
            outerCause = convert(causeInfo.outerCause)
        }
    }.build()
}

fun CauseInfo.toMsg(): CauseInfoMsg = convert(this)

val CauseInfoMsg.value: CauseInfo
    get() = CauseInfo(
            this.exceptionClassName,
            this.message,
            this.stackTraceList,
            if (this.hasOuterCause()) {
                this.outerCause.value
            } else {
                null
            }
    )