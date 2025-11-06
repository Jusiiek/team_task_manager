package com.ttm.ttm.models

import org.springframework.data.cassandra.core.mapping.Table
import org.springframework.data.cassandra.core.mapping.PrimaryKey
import java.time.Instant
import java.util.UUID

@Table("membership")
data class Membership(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    var userId: UUID,
    var projectId: UUID,
    var joinedAt: Instant = Instant.now(),
)
