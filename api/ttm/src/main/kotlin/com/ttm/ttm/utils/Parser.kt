package com.ttm.ttm.utils

import org.springframework.stereotype.Component
import java.util.UUID

@Component
class Parser {
    fun parseId(id: String): UUID {
        return try {
            UUID.fromString(id)
        } catch (e: Exception) {
            throw Exception("Could not parse id: $id, ${e.message}")
        }
    }
}
