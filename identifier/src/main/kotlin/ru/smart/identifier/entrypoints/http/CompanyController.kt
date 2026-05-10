package ru.smart.identifier.entrypoints.http

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.apache.logging.log4j.LogManager
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.smart.identifier.entities.request.company.CreateCompanyApiRequest
import ru.smart.identifier.entities.request.company.UpdateCompanyApiRequest
import ru.smart.identifier.entities.response.company.CompanyApiModel
import ru.smart.identifier.usecases.company.CreateCompanyUsecase
import ru.smart.identifier.usecases.company.DeleteCompanyUsecase
import ru.smart.identifier.usecases.company.GetCompanyUsecase
import ru.smart.identifier.usecases.company.UpdateCompanyUsecase
import javax.validation.Valid

@RestController
@RequestMapping("/smart-city/api/v1/companies")
class CompanyController(
    private val getCompanyUsecase: GetCompanyUsecase,
    private val updateCompanyUsecase: UpdateCompanyUsecase,
    private val createCompanyUsecase: CreateCompanyUsecase,
    private val deleteCompanyUsecase: DeleteCompanyUsecase
) {

    private val LOG = LogManager.getLogger(this::class.java)

    @GetMapping("{uuid}")
    @PreAuthorize("hasAuthority('USER.READ')")
    @Operation(summary = "Get company by uuid", security = [SecurityRequirement(name = "bearerAuth")])
    fun getCompany(
        @Parameter(
            description = "Company UUID. Ex: 6102a10e-e695-4a73-88db-fd13996d9d25",
            required = true
        ) @PathVariable uuid: String,
        @RequestHeader header: HttpHeaders
    ): CompanyApiModel {
        LOG.info("Host ${header.host} has got GET 'Get company by uuid' request with uuid $uuid")
        val company = getCompanyUsecase.execute(uuid)
        LOG.info("Send response after get company by uuid.  CompanyApiModel: $company")
        return company
    }

    @PostMapping
    @PreAuthorize("hasAuthority('USER.CREATE')")
    @Operation(summary = "Create company", security = [SecurityRequirement(name = "bearerAuth")])
    fun createCompany(
        @Valid @RequestBody request: CreateCompanyApiRequest,
        @RequestHeader header: HttpHeaders
    ): CompanyApiModel {
        LOG.info("Host ${header.host} has got POST 'Create company' request with request $request")
        val company = createCompanyUsecase.execute(request, false)
        LOG.info("Send response after create company.  CompanyApiModel: $company")
        return company
    }

    @PutMapping("{uuid}")
    @PreAuthorize("hasAnyAuthority('USER.UPDATE_ITSELF','USER.UPDATE_BY_ADMIN','USER.UPDATE')")
    @Operation(summary = "Update company", security = [SecurityRequirement(name = "bearerAuth")])
    fun updateCompany(
        @Parameter(
            description = "Company UUID. Ex: 6102a10e-e695-4a73-88db-fd13996d9d25",
            required = true
        ) @PathVariable uuid: String,
        @Valid @RequestBody request: UpdateCompanyApiRequest,
        @RequestHeader header: HttpHeaders
    ): CompanyApiModel {
        LOG.info("Host ${header.host} has got PUT 'Update company by uuid' request with request $request and uuid $uuid")
        return updateCompanyUsecase.execute(uuid, request)
    }

    @DeleteMapping("{uuid}/delete")
    @PreAuthorize("hasAnyAuthority('USER.UPDATE_BY_ADMIN')")
    @Operation(summary = "Delete company by admin", security = [SecurityRequirement(name = "bearerAuth")])
    fun deleteCompany(
        @Parameter(
            description = "Company UUID. Ex: 6102a10e-e695-4a73-88db-fd13996d9d25",
            required = true
        ) @PathVariable uuid: String,
        @RequestHeader header: HttpHeaders
    ): HttpStatus {
        LOG.info("Host ${header.host} has got PUT 'delete Company'")
        deleteCompanyUsecase.execute(uuid)
        return HttpStatus.OK
    }

}