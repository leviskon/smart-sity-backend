package ru.smart.common.api.entities

interface IPageRequestApiModel{

    val page: Int

    val pageSize: Int

    val sortBy: String?

    val sortOrder: String?

}
