package ru.smart.executor.entities

const val LINK_API: String = "/api"
const val LINK_API_V1: String = "$LINK_API/v1"

const val QUEUE: String = "/queue"
const val TOPIC: String = "/topic"
const val USER: String = "/user"
const val CHAT: String = "chat"
const val CHAT_TOPIC: String = "$TOPIC/$CHAT"
const val CHAT_QUEUE: String = "$QUEUE/$CHAT"
const val LINK_CHAT: String = "$LINK_API_V1/$CHAT"