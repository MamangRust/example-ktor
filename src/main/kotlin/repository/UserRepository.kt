package com.sanedge.repository

import com.sanedge.config.DatabaseManager
import com.sanedge.domain.requests.user.CreateUserRequest
import com.sanedge.domain.requests.user.UpdateUserRequest
import com.sanedge.domain.response.UserResponse
import com.sanedge.model.Users
import com.sanedge.model.UsersEntity
import java.time.Instant

interface IUserRepository{
    suspend fun CreateUser(req: CreateUserRequest): UserResponse

    suspend fun findAll(): List<UserResponse>

    suspend fun findByEmailExists(email: String): Boolean

    suspend fun findByEmail(email: String): UsersEntity

    suspend fun findById(userId: Int): UserResponse

    suspend fun updateUser(req: UpdateUserRequest): UserResponse

    suspend fun deleteUser(userId: Int)
}

class UserRepository(
    private val databaseManager: DatabaseManager,
) : IUserRepository {

    override suspend fun CreateUser(req: CreateUserRequest): UserResponse =
        databaseManager.dbQuery {
            val entity = UsersEntity.new {
                firstname = req.firstname
                lastname = req.lastname
                email = req.email
                password = req.password
                nocTransfer = req.nocTransfer ?: "0"
            }

            UserResponse.fromEntity(entity)
        }

    override suspend fun findAll(): List<UserResponse> =
        databaseManager.dbQuery {
            val entities = UsersEntity.all().toList()

            UserResponse.fromEntities(entities)
        }

    override suspend fun findByEmailExists(email: String): Boolean {
        return databaseManager.dbQuery {
            UsersEntity.find { Users.email eq email }.count() > 0
        }
    }


    override suspend fun findByEmail(email: String): UsersEntity =
        databaseManager.dbQuery {
            UsersEntity.find { Users.email eq email }
                .singleOrNull()
                ?: error("User with email '$email' not found")
        }


    override suspend fun findById(userId: Int): UserResponse =
        databaseManager.dbQuery {
            UsersEntity.findById(userId)
                ?.let { UserResponse.fromEntity(it) }
                ?: error("User with id '$userId' not found")
        }


    override suspend fun updateUser(req: UpdateUserRequest): UserResponse =
        databaseManager.dbQuery {
            val entity = req.id?.let { UsersEntity.findById(it) } ?: error("User not found")

            req.firstname?.let { entity.firstname = it }
            req.lastname?.let { entity.lastname = it }
            req.email?.let {
                if (it != entity.email && UsersEntity.find { Users.email eq it }.empty()) {
                    entity.email = it
                } else {
                    error("Email already exists")
                }
            }
            req.password?.let { entity.password = it }

            entity.updatedAt = Instant.now()

            UserResponse.fromEntity(entity)
        }

    override suspend fun deleteUser(userId: Int) =
        databaseManager.dbQuery {
            val entity = UsersEntity.findById(userId) ?: error("User not found")
            entity.delete()
        }
}
