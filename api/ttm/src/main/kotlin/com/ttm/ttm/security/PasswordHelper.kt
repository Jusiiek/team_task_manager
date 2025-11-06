package com.ttm.ttm.security

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component

@Component
class PasswordHelper {
    private val bcrypt = BCryptPasswordEncoder()

    fun hashPassword(password: String): String = bcrypt.encode(password)

    fun matches(password: String, hashedPassword: String): Boolean = bcrypt.matches(password, hashedPassword)

}