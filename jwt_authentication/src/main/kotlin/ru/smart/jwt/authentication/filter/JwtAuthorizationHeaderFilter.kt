package ru.smart.jwt.authentication.filter

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter
import org.springframework.util.AntPathMatcher
import ru.smart.jwt.authentication.ExcludeStrategy
import ru.smart.jwt.authentication.JwtConstants
import ru.smart.jwt.authentication.entity.error.ApiError
import ru.smart.common.SmartUnauthorizedException
import ru.smart.common.rpc.httpCode
import ru.smart.common.rpc.logLevel
import ru.smart.jwt.authentication.usecase.AuthenticateUseCase
import java.io.IOException
import javax.servlet.FilterChain
import javax.servlet.ServletException
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse
import org.apache.logging.log4j.LogManager

class JwtAuthorizationHeaderFilter(
    private val serviceName: String,
    authManager: AuthenticationManager,
    private val excludeStrategy: ExcludeStrategy,
    private val authenticateUseCase: AuthenticateUseCase
) : BasicAuthenticationFilter(authManager) {

    private val LOG = LogManager.getLogger(this::class.java)

    private companion object {
        private val pathMatcher = AntPathMatcher()
    }

    @Throws(IOException::class, ServletException::class)
    override fun doFilterInternal(req: HttpServletRequest, res: HttpServletResponse, chain: FilterChain) {
        val header = req.getHeader(JwtConstants.HEADER)
        if (header == null || !header.startsWith(JwtConstants.BEARER)) {
            chain.doFilter(req, res)
            return
        }

        val token = header.removePrefix(JwtConstants.BEARER).trim()
        try {
            SecurityContextHolder.getContext().authentication = authenticateUseCase.execute(token)
            chain.doFilter(req, res)
        } catch (ex: SmartUnauthorizedException) {
            val apiError = ApiError(
                ex.httpCode,
                ex.message,
                "AUTH_FAILED",
                emptyList()
            )

            //LOG.log(ex.logLevel, "apiError: $apiError", ex)
            res.status = HttpStatus.UNAUTHORIZED.value()
            res.writer.write(
                ObjectMapper().writeValueAsString(
                    ResponseEntity(
                        apiError,
                        HttpHeaders(),
                        HttpStatus.valueOf(ex.httpCode)
                    )
                )
            )
        }
    }

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        val path = request.servletPath

        val specialAuthUrl = excludeStrategy.specialAuthUrl
        if (specialAuthUrl != null && path.contains(specialAuthUrl) && request.method == HttpMethod.POST.name) {
            return false
        }

        return excludeStrategy.urlPatterns.any { pathMatcher.match(it, request.servletPath) }
    }
}
