package ru.smart.identifier.entities.response.user

import io.swagger.v3.oas.annotations.media.Schema

data class UserCompanyApiModel(

    @Schema(description = "Company uuid", required = true)
    val companyUUID: String,

    @Schema(description = "Company code", required = true)
    val companyCode: String,

    @Schema(description = "Company name", required = true)
    val companyName: String,

    val companyFormOfOrganization: String?,
    val companyTaxpayerNumber: String?,
    val companyOgrnNumber: String?,
    val companyAddress: String?,
    val companyLegalAddress: String?,
    val companyAccountNumber: String?,
    val companyBankName: String?,
    val companyBankBik: String?,
    val companyBankAccount: String?,
    val companyResponsiblePosition: String?,
    val companyResponsibleFullname: String?,
    val companyResponsiblePhone: String?,
    val companyEmail: String?,

)
