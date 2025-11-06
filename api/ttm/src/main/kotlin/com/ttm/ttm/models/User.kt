package com.ttm.ttm.models

import org.springframework.data.cassandra.core.mapping.Table
import org.springframework.data.cassandra.core.mapping.PrimaryKey
import java.time.Instant
import java.util.UUID

@Table("users")
data class User(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    var email: String,
    var username: String,
    var hashedPassword: String,
    var createdAt: Instant = Instant.now(),
    var updatedAt: Instant = Instant.now()
)
