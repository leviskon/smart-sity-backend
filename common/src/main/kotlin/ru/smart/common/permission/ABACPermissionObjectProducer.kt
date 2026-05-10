package ru.smart.common.permission

import ru.smart.common.grpc.gen.ABACPermissionObjectMsg

interface ABACPermissionObjectProducer {
    fun toPermissionObject(): ABACPermissionObjectMsg
}
