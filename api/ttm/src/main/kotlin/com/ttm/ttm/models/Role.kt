package com.ttm.ttm.models

import com.ttm.ttm.enums.Permissions
import org.springframework.data.cassandra.core.mapping.Table
import org.springframework.data.cassandra.core.mapping.PrimaryKey
import java.time.Instant
import java.util.UUID

@Table("roles")
data class Role(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    var name: String,
    var membershipId: UUID,
    var createdAt: Instant = Instant.now(),
    var permissions: Set<Permissions> = HashSet(),
)
