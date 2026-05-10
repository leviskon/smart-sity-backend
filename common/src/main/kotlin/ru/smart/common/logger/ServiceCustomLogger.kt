package ru.smart.common.logger

import org.apache.logging.log4j.Level
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.core.Logger
import org.apache.logging.log4j.core.LoggerContext
import org.apache.logging.log4j.message.MessageFactory
import ru.smart.logger.Marker

/**
 *  ServiceCustomLogger is used for logging with mdc.
 *  It has to be used instead of log4j.LogManager
 *  for non metric logs
 */
open class ServiceCustomLogger(
    context: LoggerContext?,
    name: String?,
    messageFactory: MessageFactory?
) : Logger(context, name, messageFactory), IDefaultCustomLogger {

    private val FQCN = ServiceCustomLogger::class.java.name

    override fun debug(logMessage: String, arg: Throwable) {
        buildMdcContext(Marker.serviceMarker.toString())
        logIfEnabled(FQCN, Level.DEBUG, Marker.serviceMarker, logMessage, arg)
        threadMdcContextClear()
    }

    override fun debug(logMessage: String) {
        buildMdcContext(Marker.serviceMarker.toString())
        logIfEnabled(FQCN, Level.DEBUG, Marker.serviceMarker, logMessage)
        threadMdcContextClear()
    }

    override fun error(logMessage: String, arg: Throwable) {
        buildMdcContext(Marker.serviceMarker.toString())
        logIfEnabled(FQCN, Level.ERROR, Marker.serviceMarker, logMessage, arg)
        threadMdcContextClear()
    }

    override fun error(logMessage: String) {
        buildMdcContext(Marker.serviceMarker.toString())
        logIfEnabled(FQCN, Level.ERROR, Marker.serviceMarker, logMessage)
        threadMdcContextClear()
    }

    override fun fatal(logMessage: String, arg: Throwable) {
        buildMdcContext(Marker.serviceMarker.toString())
        logIfEnabled(FQCN, Level.FATAL, Marker.serviceMarker, logMessage, arg)
        threadMdcContextClear()
    }

    override fun fatal(logMessage: String) {
        buildMdcContext(Marker.serviceMarker.toString())
        logIfEnabled(FQCN, Level.FATAL, Marker.serviceMarker, logMessage)
        threadMdcContextClear()
    }

    override fun info(logMessage: String, arg: Throwable) {
        buildMdcContext(Marker.serviceMarker.toString())
        logIfEnabled(FQCN, Level.INFO, Marker.serviceMarker, logMessage, arg)
        threadMdcContextClear()
    }

    override fun info(logMessage: String) {
        buildMdcContext(Marker.serviceMarker.toString())
        logIfEnabled(FQCN, Level.INFO, Marker.serviceMarker, logMessage)
        threadMdcContextClear()
    }

    override fun warn(logMessage: String, arg: Throwable) {
        buildMdcContext(Marker.serviceMarker.toString())
        logIfEnabled(FQCN, Level.WARN, Marker.serviceMarker, logMessage, arg)
        threadMdcContextClear()
    }

    override fun warn(logMessage: String) {
        buildMdcContext(Marker.serviceMarker.toString())
        logIfEnabled(FQCN, Level.WARN, Marker.serviceMarker, logMessage)
        threadMdcContextClear()
    }

    override fun log(level: Level, logMessage: String, arg: Throwable) {
        buildMdcContext(Marker.serviceMarker.toString())
        logIfEnabled(FQCN, level, Marker.serviceMarker, logMessage, arg)
        threadMdcContextClear()
    }

    companion object {
        fun getLogger(aClass: Class<*>): ServiceCustomLogger = getLogger(aClass.name)

        fun getLogger(name: String): ServiceCustomLogger {
            val logger = LogManager.getLogger(name) as Logger
            return ServiceCustomLogger(logger.context, logger.name, logger.getMessageFactory())
        }
    }
}
