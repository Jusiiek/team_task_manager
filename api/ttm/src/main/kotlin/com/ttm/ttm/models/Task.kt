package com.ttm.ttm.models

import com.ttm.ttm.enums.TaskStatus
import org.springframework.data.cassandra.core.mapping.Table
import org.springframework.data.cassandra.core.mapping.PrimaryKey
import java.time.Instant
import java.util.UUID

@Table("tasks")
data class Task(
    @PrimaryKey val id: UUID = UUID.randomUUID(),
    var title: String,
    var description: String? = null,
    var createdAt: Instant = Instant.now(),
    var updatedAt: Instant = Instant.now(),
    var createdBy: UUID,
    var assignedTo: UUID,
    var status: TaskStatus = TaskStatus.BACKLOG,
    var projectId: UUID? = null,
)
