package com.ttm.ttm.models

import org.springframework.data.cassandra.core.mapping.Table
import org.springframework.data.cassandra.core.mapping.PrimaryKey
import java.time.Instant
import java.util.UUID

@Table(value = "refresh_token")
data class RefreshToken(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    val userId: UUID,
    val createdAt: Instant = Instant.now(),
    val expiresAt: Instant,
    val hashedToken: String
)
