package ru.smart.executor.entities.request

interface PageRequestApiModel{

    val page: Int

    val pageSize: Int

    val sortBy: String?

    val sortOrder: String?

}
