package ru.smart.permissions.api.entrypoints

import org.springframework.http.HttpHeaders
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.smart.permissions.api.entities.PermissionResponse
import ru.smart.permissions.api.usecase.GetPermissionsPolicySetUseCase

@RestController
@RequestMapping("/\${mobile.url_path_prefix}/api/v1/permissions")
class PermissionsController(
    private val getPermissionsPolicySetUseCase: GetPermissionsPolicySetUseCase
) {
//    private val LOG = LogManager.getLogger(this::class.java)
    @GetMapping(produces = ["application/json"])
    @PreAuthorize("hasAuthority('PERMISSION.READ')")
    fun permissions(@RequestHeader header: HttpHeaders): PermissionResponse {
//        log.info("Host ${header.host} has got GET 'permissions' request")
        val response = getPermissionsPolicySetUseCase.execute()
//        log.info("Send response after Get permissions . RoleApiModel: $response")
        return response
    }
}
