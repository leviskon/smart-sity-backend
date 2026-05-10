package ru.smart.identifier.dataproviders.postgres.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.hibernate.annotations.GenericGenerator
import ru.smart.common.domain.dataproviders.postgres.entities.CreatedAbstractEntity
import java.util.*
import javax.persistence.Column
import javax.persistence.Entity
import javax.persistence.GeneratedValue
import javax.persistence.Id
import javax.persistence.Table
import javax.validation.constraints.NotNull

@Entity
@Table(name = "smart_company_histories")
@JsonIgnoreProperties(ignoreUnknown = true)
data class CompanyHistory(
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "company_history_uuid")
    @NotNull
    val companyHistoryUUID: UUID = UUID.randomUUID(),

    @Column(name = "company_uuid")
    @NotNull
    val companyUUID: UUID,

    @Column(name = "company_name")
    @NotNull
    val companyName: String,

    @Column(name = "company_note")
    val companyNote: String?,

    @Column(name = "company_logo_file_uuid")
    val companyLogoFileUUID: String? = null,

    @Column(name = "company_status")
    val companyStatus: String = "ACTIVE",

    @Column(name = "company_address")
    val companyAddress: String?,

    @Column(name = "company_legal_address")
    val companyLegalAddress: String?,

    @Column(name = "company_kind_of_activity")
    val companyKindOfActivity: String?,

    @Column(name = "company_form_of_organization")
    val companyFormOfOrganization: String?,

    @Column(name = "company_taxpayer_number")
    val companyTaxpayerNumber: String?,

    @Column(name = "deleted")
    @NotNull
    val deleted: Boolean = false,

    @Column(name = "company_confirmed")
    @NotNull
    val companyConfirmed: Boolean = false

): CreatedAbstractEntity()