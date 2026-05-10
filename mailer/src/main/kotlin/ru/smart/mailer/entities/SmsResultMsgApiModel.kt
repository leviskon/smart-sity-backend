package ru.smart.mailer.entities

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty

data class SmsResultMsgApiModel(
    @field:JacksonXmlProperty(localName = "err_code")
    val errorCode: String,

    @field:JacksonXmlProperty(localName = "text")
    val errorText: String,

    @field:JacksonXmlProperty(localName = "type")
    val errorType: String,
)
