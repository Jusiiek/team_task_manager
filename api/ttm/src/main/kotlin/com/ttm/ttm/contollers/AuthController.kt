package com.ttm.ttm.contollers

import com.ttm.ttm.security.AuthService
import com.ttm.ttm.security.AuthService.AuthenticatedResponse
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Pattern
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService,
) {

    data class LoginRequest(
        @field:Email(message = "Invalid email format.")
        val email: String,
        @field:Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{10,}$",
            message = "Password must be at least 10 characters long and include at least one lowercase letter, one uppercase letter, and one digit."
        )
        val password: String
    )

    data class RegisterRequest(
        @field:Email(message = "Invalid email format.")
        val email: String,
        @field:Pattern(
            regexp = """^[A-Za-z0-9]{6,}$""",
            message = "Username must be at least 6 characters long and contain only letters and digits."
        )
        val username: String,
        @field:Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{10,}$",
            message = "Password must be at least 10 characters long and include at least one lowercase letter, one uppercase letter, and one digit."
        )
        val password: String
    )

    data class RefreshRequest(
        val refreshToken: String,
    )

    @PostMapping("/register")
    fun register(
        @RequestBody body: RegisterRequest
    ) {
        authService.register(
            body.email,
            body.username,
            body.password
        )
    }

    @PostMapping("/login")
    fun login(
        @RequestBody body: LoginRequest
    ): AuthenticatedResponse {
        return authService.login(body.email, body.password)
    }

    @PostMapping("/refresh")
    fun refresh(
        @RequestBody body: RefreshRequest
    ): AuthenticatedResponse {
        return authService.refresh(body.refreshToken)
    }

}