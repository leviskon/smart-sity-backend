package ru.smart.logger

import org.apache.logging.log4j.MarkerManager

class Marker {
    companion object {
        val serviceMarker = MarkerManager.getMarker("service_log")!!
        val metricMarker = MarkerManager.getMarker("metric_log")!!
    }
}
