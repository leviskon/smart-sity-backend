package ru.smart.mailer.entities

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement

/**
<response>
    <msg>
        <err_code>628</err_code>
        <text>
            � ������ ������������ ������� �������� ��������� ������ �� �����, ������� �������� � ������� ��������.
        </text>
        <type>error</type>
    </msg>
    <data/>
</response>

/* XML */
<response>
    <msg>
        <err_code>0</err_code>
        <text>OK</text>
        <type>message</type>
    </msg>
    <data>
        <id>21528183</id>
        <credits>0.60</credits>
        <n_raw_sms>1</n_raw_sms>
        <sender_name>MyBrandName</sender_name>
    </data>
</response>
**/
@JacksonXmlRootElement(localName = "response")
data class SmsResultApiModel(

    @field:JacksonXmlProperty(localName = "msg")
    val resultMessage: SmsResultMsgApiModel,

)