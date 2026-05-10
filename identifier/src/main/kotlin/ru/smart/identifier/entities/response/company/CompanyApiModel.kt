package ru.smart.identifier.entities.response.company

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.v3.oas.annotations.media.Schema
import ru.smart.common.api.entities.ApiModelConstants

data class CompanyApiModel(
    @JsonProperty(value = "uuid")
    @Schema(description = "Company UUID", required = true, example = ApiModelConstants.UUID_EXAMPLE)
    val companyUUID: String,

    @Schema(description = "Company code", required = true)
    val companyCode: String,

    @Schema(description = "Company name", required = true)
    val companyName: String,

    @Schema(description = "Сompany note", required = false)
    val companyNote: String?,

    @Schema(description = "Company logo file uuid", required = false)
    val companyLogoFileUUID: String?,

    @Schema(description = "Company status", required = false)
    val companyStatus: String = "ACTIVE",

    @Schema(description = "Company address", required = false)
    val companyAddress: String?,

    @Schema(description = "Company legal address", required = false)
    val companyLegalAddress: String?,

    @Schema(description = "Company kind of activity", required = false)
    val companyKindOfActivity: String?,

    @Schema(description = "Company form of organization", required = false)
    val companyFormOfOrganization: String?,

    @Schema(description = "Company taxpayer number", required = false)
    val companyTaxpayerNumber: String?,
)
