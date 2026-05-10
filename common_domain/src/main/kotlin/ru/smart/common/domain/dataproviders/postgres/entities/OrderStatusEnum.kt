package ru.smart.common.domain.dataproviders.postgres.entities

/**
 * Статус заявки
 * @date 07.11.2019
 * @author Savoskin
 */
enum class OrderStatusEnum( val description: String ) {
    CREATED("Создан"),
    CLOSED("Закрыт"),
    CANCELLED("Отменен")
}
