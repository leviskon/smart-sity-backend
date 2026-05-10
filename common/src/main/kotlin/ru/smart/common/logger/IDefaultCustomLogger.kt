package ru.smart.common.logger

import org.apache.logging.log4j.ThreadContext

/** IDefaultCustomLogger is used for adding
 *  mdc to log function
 */
interface IDefaultCustomLogger {
    fun debug(logMessage: String, arg: Throwable)

    fun debug(logMessage: String)

    fun error(logMessage: String, arg: Throwable)

    fun error(logMessage: String)

    fun fatal(logMessage: String, arg: Throwable)

    fun fatal(logMessage: String)

    fun info(logMessage: String)

    fun warn(logMessage: String, arg: Throwable)

    fun warn(logMessage: String)

    fun getPath(): String {
        var metricFullName =  StringBuilder().append(System.getenv("DATACENTER"))
            .append(".").append(System.getenv("RACKNAME")).append(".").append(System.getenv("HOSTNAME"))
            .append(".")
        return metricFullName.toString()
    }

    fun buildMdcContext(logType: String) {
        val path =  StringBuilder().append(getPath())
            .append(Thread.currentThread().stackTrace[4].className).append(".").append(Thread.currentThread().stackTrace[4].methodName).toString()

        ThreadContext.put("path",  path)
        ThreadContext.put("logType", logType)

    }

    fun threadMdcContextClear() {
        ThreadContext.remove("path")
        ThreadContext.remove("logType")
        ThreadContext.remove("metricName")
        ThreadContext.remove("metricName")
        ThreadContext.remove("metricValue")
        ThreadContext.remove("metricType")

    }
}
