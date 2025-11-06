package com.ttm.ttm.repositories

import java.util.UUID
import org.springframework.data.cassandra.repository.CassandraRepository
import org.springframework.stereotype.Repository
import com.ttm.ttm.models.Task

@Repository
interface TaskRepository: CassandraRepository<Task, UUID> {
    fun findByProjectId(projectId: UUID): Task?
    fun findByAssignedTo(assignedTo: UUID): Task?
}
