package com.ttm.ttm.repositories

import java.util.UUID
import org.springframework.data.cassandra.repository.CassandraRepository
import org.springframework.stereotype.Repository
import com.ttm.ttm.models.Role

@Repository
interface RoleRepository: CassandraRepository<Role, UUID>  {
    fun findByMembershipId(membershipId: UUID): Role?
}