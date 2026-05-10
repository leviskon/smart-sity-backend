package ru.smart.filestorage.entrypoints.actuator

import org.springframework.boot.actuate.endpoint.annotation.Endpoint
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation
import org.springframework.stereotype.Component
import org.apache.logging.log4j.LogManager


@Component
@Endpoint(id = "alive-endpoint")
class AliveEndpoint {

    private val LOG = LogManager.getLogger(AliveEndpoint::class.java)

    @ReadOperation
    fun check(): Int {
        LOG.info("I'm alive")
        return 200
    }
}
