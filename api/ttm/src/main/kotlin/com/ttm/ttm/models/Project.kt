package com.ttm.ttm.models

import org.springframework.data.cassandra.core.mapping.Table
import org.springframework.data.cassandra.core.mapping.PrimaryKey
import java.time.Instant
import java.util.UUID

@Table("projects")
data class Project(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    var name: String,
    var description: String? = null,
    var createdBy: UUID,
    var createdAt: Instant = Instant.now(),
)
