package com.ttm.ttm.repositories

import java.util.UUID
import org.springframework.data.cassandra.repository.CassandraRepository
import org.springframework.stereotype.Repository
import com.ttm.ttm.models.Project

@Repository
interface ProjectRepository: CassandraRepository<Project, UUID> {
    fun findByCreatedBy(createdBy: UUID): Project
}