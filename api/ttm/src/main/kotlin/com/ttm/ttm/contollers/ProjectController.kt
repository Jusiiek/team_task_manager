package com.ttm.ttm.contollers

import com.ttm.ttm.annotations.CurrentActiveUser
import com.ttm.ttm.enums.Permissions
import com.ttm.ttm.models.Membership
import com.ttm.ttm.models.Project
import com.ttm.ttm.models.Role
import com.ttm.ttm.models.User
import com.ttm.ttm.repositories.MembershipRepository
import com.ttm.ttm.repositories.ProjectRepository
import com.ttm.ttm.repositories.RoleRepository
import org.springframework.http.ResponseEntity
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant
import java.util.UUID

@RestController
@RequestMapping("/projects")
class ProjectController(
    private val projectRepository: ProjectRepository,
    private val membershipRepository: MembershipRepository,
    private val roleRepository: RoleRepository,
) {

    data class ProjectRequest(
        @field:NotBlank val name: String,
        var description: String? = "",
    )

    data class ProjectResponse(
        val id: String,
        val name: String,
        var description: String? = "",
        var createdAt: Instant,
    )

    private fun Project.toResponse(): ProjectResponse {
        return ProjectResponse(
            id = id.toString(),
            name = name,
            description = description,
            createdAt = createdAt,
        )
    }

    @PostMapping
    fun create(
        @RequestBody request: ProjectRequest,
        @CurrentActiveUser user: User,
    ): ProjectResponse {
        val project = projectRepository.save<Project>(
            Project(
                name = request.name,
                description = request.description,
                createdBy = user.id
            )
        )

        val membership = membershipRepository.save<Membership>(
            Membership(
                userId = user.id,
                projectId = project.id
            )
        )

        roleRepository.save<Role>(
            Role(
                name = "Owner",
                membershipId = membership.id,
                permissions = enumValues<Permissions>().toSet()
            )
        )

        return project.toResponse()
    }

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: UUID,
        @Valid @RequestBody request: ProjectRequest
    ): ResponseEntity<ProjectResponse> {
        val existing = projectRepository.findById(id)
        return if (existing.isPresent) {
            val updated = existing.get().apply {
                name = request.name
                description = request.description
            }
            ResponseEntity.ok(projectRepository.save(updated).toResponse())
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @DeleteMapping("/{id}")
    fun delete(
        @PathVariable id: UUID,
    ): ResponseEntity<Void> {
        val existing = projectRepository.findById(id)
        return if (existing.isPresent) {
            projectRepository.deleteById(id)
            ResponseEntity.noContent().build()
        } else {
            ResponseEntity.notFound().build()
        }
    }
}