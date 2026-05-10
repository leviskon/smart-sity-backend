package ru.smart.common.domain.dataproviders.postgres

import ru.smart.common.SmartInternalErrorException
import ru.smart.common.SmartSQLException
import ru.smart.common.rpc.toCauseInfo
import java.sql.Connection
import java.sql.ResultSet
import java.sql.SQLException

open class DataSourceService(
    private val connection: Connection
) {

    open fun executeQuery(executeQueryText: String): ResultSet {
        return try {
            try {
                val stmt = connection.createStatement()
                return stmt!!.executeQuery(executeQueryText)
            } catch (ex: SQLException) {
                throw SmartSQLException("SQL error executeScript: ${ex.message}", ex.toCauseInfo())
            }
        } catch (ex: Exception) {
            throw SmartInternalErrorException("Unknown error executeScript: ${ex.message}", ex.toCauseInfo())
        }
    }

    open fun executeScript(executeScriptText: String): Int {
        return try {
            try {
                val stmt = connection.createStatement()
                stmt!!.executeUpdate(executeScriptText)
            } catch (ex: SQLException) {
                throw SmartSQLException("SQL error executeScript: ${ex.message}", ex.toCauseInfo())
            }
        } catch (ex: Exception) {
            throw SmartInternalErrorException("Unknown error executeScript: ${ex.message}", ex.toCauseInfo())
        }
    }

}
