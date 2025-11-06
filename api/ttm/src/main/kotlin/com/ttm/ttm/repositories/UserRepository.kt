package com.ttm.ttm.repositories

import java.util.UUID
import org.springframework.data.cassandra.repository.CassandraRepository
import org.springframework.stereotype.Repository
import com.ttm.ttm.models.User

@Repository
interface UserRepository: CassandraRepository<User, UUID> {
    fun existsByEmail(email: String): Boolean
    fun existsByUsername(username: String): Boolean
    fun findByEmail(email: String): User?
}
