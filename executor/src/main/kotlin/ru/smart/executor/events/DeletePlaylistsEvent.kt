package ru.smart.executor.events

import org.springframework.context.ApplicationEvent
import java.util.UUID

class DeletePlaylistsEvent(
    source: Any,
    val playlistUUIDs: Set<UUID>,
) : ApplicationEvent(source)
