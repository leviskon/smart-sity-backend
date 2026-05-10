package ru.smart.common.domain.dataproviders.postgres.entities.interfaces

interface SoftDeleteEntity {
    val deleted: Boolean
}