package ru.smart.common.api.entities

/**
 * Ответ на запрос получения сущностей по странично.
 * В целом это общий класс, который можно применять для любых сущностей, с одним дополнением
 * Например если брать публикацию, то дополнением будем профиль.
 *
 * @date 05.02.2024
 * @author Savoskin
 */
data class BasePageResponseApiModel<out T>(
    val items: List<T>,             //Список основных сущностей
    val addition: Map<String, Any>, //Дополнительные сущности
    val totalSize: Long,            //Общее кол-во сущностей
    val pageSize: Int,              //Размер страницы
    val pageCount: Int,             //Кол-во страниц
    val pageSelected: Int           //Номер выбранной страницы (начиная с нуля)
)
