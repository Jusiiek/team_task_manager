package com.ttm.ttm.repositories

import com.ttm.ttm.models.RefreshToken
import org.springframework.data.cassandra.repository.CassandraRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface RefreshTokenRepository: CassandraRepository<RefreshToken, UUID> {
    fun findByUserIdAndHashedToken(userId: UUID, hashedToken: String): RefreshToken?
    fun deleteByUserIdAndHashedToken(userId: UUID, hashedToken: String)
}