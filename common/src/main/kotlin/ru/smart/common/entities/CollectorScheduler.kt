package ru.smart.common.entities

interface CollectorScheduler {
    fun refreshPairs()
    fun deleteQuoteHistory()
}