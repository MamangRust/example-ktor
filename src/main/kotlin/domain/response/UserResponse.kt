package com.sanedge.domain.response

import com.sanedge.model.UsersEntity
import java.time.LocalDateTime
import java.time.ZoneId


data class UserResponse(
    val userId: Int,
    val firstname: String,
    val lastname: String,
    val email: String,
    val nocTransfer: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    companion object {
        private val zoneId = ZoneId.systemDefault()
        fun fromEntity(entity: UsersEntity): UserResponse =
            UserResponse(
                userId = entity.id.value,
                firstname = entity.firstname,
                lastname = entity.lastname,
                email = entity.email,
                nocTransfer = entity.nocTransfer,
                createdAt = entity.createdAt.atZone(zoneId).toLocalDateTime(),
                updatedAt = entity.updatedAt.atZone(zoneId).toLocalDateTime()
            )

        fun fromEntities(entities: List<UsersEntity>): List<UserResponse> =
            entities.map { fromEntity(it) }
    }
}