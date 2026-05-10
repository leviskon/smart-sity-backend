package ru.smart.executor.events

import org.springframework.context.ApplicationEvent
import java.util.*

class PlaylistChangeEvent(
    source: Any,
    val playlistUUID: UUID
) : ApplicationEvent(source)