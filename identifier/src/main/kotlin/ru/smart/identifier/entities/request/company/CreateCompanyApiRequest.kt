package ru.smart.identifier.entities.request.company

import io.swagger.v3.oas.annotations.media.Schema
import javax.validation.constraints.Size

data class CreateCompanyApiRequest(
    @Schema(description = "Company code", required = true)
    @field:Size(max = 16)
    val companyCode: String,

    @Schema(description = "Company name", required = true)
    @field:Size(max = 255)
    val companyName: String,

    @Schema(description = "Company note", required = false)
    @field:Size(max = 1024)
    val companyNote: String? = null,

    @Schema(description = "Company status", required = false)
    @field:Size(max = 64)
    val companyStatus: String = "ACTIVE",

    @Schema(description = "Company address", required = false)
    @field:Size(max = 255)
    val companyAddress: String? = null,

    @Schema(description = "Company legal address", required = true)
    @field:Size(max = 255)
    val companyLegalAddress: String,

    @Schema(description = "Company kind of activity", required = false)
    @field:Size(max = 255)
    val companyKindOfActivity: String? = null,

    @Schema(description = "Company form of organization", required = false)
    @field:Size(max = 255)
    val companyFormOfOrganization: String? = null,

    @Schema(description = "Company taxpayer number", required = true)
    @field:Size(max = 255)
    val companyTaxpayerNumber: String
)
