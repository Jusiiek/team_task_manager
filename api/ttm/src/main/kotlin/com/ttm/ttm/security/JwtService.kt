package com.ttm.ttm.security

import com.ttm.ttm.models.User
import com.ttm.ttm.utils.Parser
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import java.util.Base64
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatusCode
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.util.Date
import java.util.UUID

@Service
class JwtService(
    @Value("\${jwt.secret}") private val jwtSecret: String,
    private val parser: Parser
) {
    private val secretKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(jwtSecret))
    val accessTokenValidityMs = 15L * 60 * 1000L // 15 min
    val refreshTokenValidityMs = 30L * 24 * 60 * 60 * 1000L // 30 days

    private val accessTokenType = "access"
    private val refreshTokenType = "refresh"

    private fun generateToken(
        user: User,
        type: String,
        expiry: Long
    ): String {
        val now = Date()
        val expiryDate = Date(now.time + expiry)

        return Jwts.builder()
            .subject(user.id.toString())
            .claim("type", type)
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(secretKey, Jwts.SIG.HS256)
            .compact()
    }

    fun generateAccessToken(user: User): String {
        return generateToken(user, accessTokenType, accessTokenValidityMs)
    }

    fun generateRefreshToken(user: User): String {
        return generateToken(user, refreshTokenType, refreshTokenValidityMs)
    }

    fun validateAccessToken(token: String): Boolean {
        val tokenType = parseType(token) as? String ?: return false
        return tokenType == accessTokenType
    }

    fun validateRefreshToken(token: String): Boolean {
        val tokenType = parseType(token) as? String ?: return false
        return tokenType == refreshTokenType
    }

    private fun parseType(token: String): String? {
        val claims = parseAllClaims(token) ?: return null
        return claims["type"] as? String
    }

    fun getUserIdFromToken(token: String): UUID {
        val claims = parseAllClaims(token) ?: throw ResponseStatusException(
            HttpStatusCode.valueOf(401), "Invalid token"
        )
        val userId = claims["userId"] as String
        return parser.parseId(userId)
    }

    private fun parseAllClaims(token: String): Claims? {
        val rawToken = if(token.startsWith("Bearer ")) {
            token.removePrefix("Bearer ")
        } else token
        return try {
            Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(rawToken)
                .payload
        } catch (e: Exception) {
            null
        }
    }
}