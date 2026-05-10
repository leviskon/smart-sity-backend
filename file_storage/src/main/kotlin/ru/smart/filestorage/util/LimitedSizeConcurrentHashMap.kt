package ru.smart.filestorage.util

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue

class LimitedSizeConcurrentHashMap<Key, Value>(private val maxSize: Int) {
    private val map = ConcurrentHashMap<Key, Value>()
    private val keysQueue = ConcurrentLinkedQueue<Key>()

    fun put(key: Key, value: Value) {
        if (map.size >= maxSize) {
            val oldestKey = keysQueue.poll()
            oldestKey?.let { map.remove(it) }
        }
        map[key] = value
        keysQueue.add(key)
    }

    fun computeIfAbsent(key: Key, mappingFunction: () -> Value) : Value {
        return map.computeIfAbsent(key) {
            synchronized(this) {
                if (map.size >= maxSize) {
                    removeOldest()
                }
                val newValue = mappingFunction()
                keysQueue.add(key)
                newValue
            }
        }
    }

    fun get(key: Key): Value? = map[key]

    fun getOrPut(key: Key, mappingFunction: () -> Value): Value {
        return map[key] ?: synchronized(this) {
            map[key] ?: run {
                if (map.size >= maxSize) {
                    removeOldest()
                }
                val newValue = mappingFunction()
                map[key] = newValue
                keysQueue.add(key)
                newValue
            }
        }
    }

    fun getAll(): Map<Key, Value> = map.toMap()

    private fun removeOldest() {
        val oldestKey = keysQueue.poll()
        oldestKey?.let { map.remove(it) }
    }

    override fun toString(): String = map.toString()
}