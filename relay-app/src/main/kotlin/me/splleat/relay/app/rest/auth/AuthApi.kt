package me.splleat.relay.app.rest.auth

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import me.splleat.relay.app.rest.auth.dto.CsrfTokenResponse
import me.splleat.relay.app.rest.auth.dto.LoginRequest
import org.springframework.http.ResponseEntity
import org.springframework.security.web.csrf.CsrfToken

@Tag(name = "Auth", description = "인증")
interface AuthApi {

    @Operation(summary = "로그인")
    @ApiResponses(
        ApiResponse(responseCode = "204", description = "로그인 성공, 세션 쿠키 발급"),
        ApiResponse(responseCode = "400", description = "요청 형식이 올바르지 않음"),
        ApiResponse(responseCode = "401", description = "이메일 또는 비밀번호가 일치하지 않음"),
        ApiResponse(responseCode = "403", description = "비활성화된 사용자")
    )
    fun login(
        request: LoginRequest,
        @Parameter(hidden = true) httpRequest: HttpServletRequest,
        @Parameter(hidden = true) httpResponse: HttpServletResponse,
    ): ResponseEntity<Unit>

    @Operation(summary = "CSRF 토큰 발급, 상태를 변경하는 요청의 X-CSRF-TOKEN 헤더에 사용")
    @ApiResponse(responseCode = "200")
    fun getCsrfToken(@Parameter(hidden = true) csrfToken: CsrfToken): ResponseEntity<CsrfTokenResponse>
}
