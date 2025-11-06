package com.ttm.ttm.security

import com.ttm.ttm.models.RefreshToken
import com.ttm.ttm.models.User
import com.ttm.ttm.repositories.RefreshTokenRepository
import com.ttm.ttm.repositories.UserRepository
import org.springframework.data.cassandra.core.CassandraTemplate
import org.springframework.data.cassandra.core.InsertOptions
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.security.MessageDigest
import java.time.Instant
import java.util.Base64

@Service
class AuthService(
    private val jwtService: JwtService,
    private val userRepository: UserRepository,
    private val passwordHelper: PasswordHelper,
    private val cassandraTemplate: CassandraTemplate,
    private val refreshTokenRepository: RefreshTokenRepository
) {
    data class AuthenticatedResponse(
        val accessToken: String,
        val refreshToken: String,
    )

    fun register(email: String, username: String, password: String): User? {
        if (userRepository.existsByEmail(email)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST,
                "User with email $email already exists")
        }
        if (userRepository.existsByUsername(username)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST,
                "User with username $username already exists")
        }

        return userRepository.save<User>(
            User(
                email = email,
                username = username,
                hashedPassword = passwordHelper.hashPassword(password)
            )
        )
    }

    fun login(email: String, password: String): AuthenticatedResponse {
        val user = userRepository.findByEmail(email)
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid credentials")

        if (!passwordHelper.matches(password, user.hashedPassword)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid credentials")
        }

        val newAccessToken = jwtService.generateAccessToken(user)
        val newRefreshToken = jwtService.generateRefreshToken(user)

        storeRefreshToken(
            user,
            newRefreshToken,
        )

        return AuthenticatedResponse(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }

    @Transactional
    fun refresh(refreshToken: String): AuthenticatedResponse {
        if (!jwtService.validateRefreshToken(refreshToken)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token")
        }

        val userId = jwtService.getUserIdFromToken(refreshToken)
        val user = userRepository.findById(userId).orElseThrow {
            ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token")
        }

        val hashed = hashToken(refreshToken)
        refreshTokenRepository.findByUserIdAndHashedToken(user.id, refreshToken)
            ?: throw ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Refresh token not recognized"
            )

        refreshTokenRepository.deleteByUserIdAndHashedToken(user.id, hashed)

        val newAccessToken = jwtService.generateAccessToken(user)
        val newRefreshToken = jwtService.generateRefreshToken(user)

        storeRefreshToken(
            user,
            newRefreshToken,
        )

        return AuthenticatedResponse(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }

    private fun storeRefreshToken(user: User, rawRefreshToken: String) {
        val hashed = hashToken(rawRefreshToken)
        val expiryMs = jwtService.refreshTokenValidityMs
        val expiresAt = Instant.now().plusMillis(expiryMs)
        val ttlSeconds = (expiryMs / 1000).toInt()

        val refreshToken = RefreshToken(
            userId = user.id,
            expiresAt = expiresAt,
            hashedToken = hashed
        )

        val options = InsertOptions.builder()
            .ttl(ttlSeconds).build()

        cassandraTemplate.insert(refreshToken, options)
    }

    private fun hashToken(token: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(token.encodeToByteArray())
        return Base64.getEncoder().encodeToString(hashBytes)
    }
}