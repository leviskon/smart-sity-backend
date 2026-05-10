package ru.smart.executor.util.file

import org.springframework.http.HttpHeaders
import org.springframework.web.multipart.MultipartFile
import ru.smart.common.SmartValidationException
import ru.smart.common.entities.DashboardContentTypeEnum
import ru.smart.common.entities.FileTypeEnum
import ru.smart.executor.entities.response.file.FileApiModel

internal fun MultipartFile.getFileTypeEnum(): FileTypeEnum {
    val fileName = originalFilename ?: throw SmartValidationException("original name of file is empty!")
    return FileTypeEnum.valueOf(fileName.split(".").last().toString().uppercase())
}

internal fun MultipartFile.getContentTypeEnum(): DashboardContentTypeEnum {
    return DashboardContentTypeEnum.valueOf(contentType!!.substringBefore("/").uppercase())
}

internal fun FileApiModel.generateFileApiModelHttpHeader() : HttpHeaders {
    val headers = HttpHeaders()
    headers.add("Content-Disposition", "attachment")
    headers.add("Location", this.filePath)
    return headers
}
