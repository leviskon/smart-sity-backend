package ru.smart.common.entities

interface HistoryWsController {
    fun sendMessageToStore(messageJSON: String)
}