package com.ttm.ttm.repositories

import java.util.UUID
import org.springframework.data.cassandra.repository.CassandraRepository
import org.springframework.stereotype.Repository
import com.ttm.ttm.models.Membership

@Repository
interface MembershipRepository: CassandraRepository<Membership, UUID> {
    fun findByUserIdAndProjectId(userId: UUID, projectId: UUID): Membership?
}