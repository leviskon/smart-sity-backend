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
@Table(name = "smart_companies")
@JsonIgnoreProperties(ignoreUnknown = true)
data class Company(
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(
        name = "UUID",
        strategy = "org.hibernate.id.UUIDGenerator"
    )
    @Column(name = "company_uuid", unique = true)
    @NotNull
    val companyUUID: UUID = UUID.randomUUID(),

    @Column(name = "company_code")
    @NotNull
    val companyCode: String,

): CreatedAbstractEntity()