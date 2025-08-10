package com.sanedge.repository

import com.sanedge.config.DatabaseManager
import com.sanedge.domain.requests.withdraw.CreateWithdrawRequest
import com.sanedge.domain.requests.withdraw.UpdateWithdrawRequest
import com.sanedge.domain.response.WithdrawResponse
import com.sanedge.model.Users
import com.sanedge.model.UsersEntity
import com.sanedge.model.Withdraws
import com.sanedge.model.WithdrawsEntity
import org.jetbrains.exposed.dao.id.EntityID

interface IWithdrawRepository {
    suspend fun findAll(): List<WithdrawResponse>
    suspend fun findById(id: Int): WithdrawResponse?
    suspend fun findByUsers(userId: Int): List<WithdrawResponse>
    suspend fun findByUser(userId: Int): WithdrawResponse?
    suspend fun create(input: CreateWithdrawRequest): WithdrawResponse
    suspend fun update(input: UpdateWithdrawRequest): WithdrawResponse
    suspend fun delete(id: Int)
}

class WithdrawRepository(private val databaseManager: DatabaseManager) : IWithdrawRepository {

    override suspend fun findAll(): List<WithdrawResponse> = databaseManager.dbQuery {
       val entities = WithdrawsEntity.all().toList()

        WithdrawResponse.fromEntities(entities)
    }

    override suspend fun findById(id: Int): WithdrawResponse =
        databaseManager.dbQuery {
            WithdrawsEntity.findById(id)
                ?.let { WithdrawResponse.fromEntity(it) }
                ?: error("Withdraw with id '$id' not found")
        }

    override suspend fun findByUsers(userId: Int): List<WithdrawResponse> = databaseManager.dbQuery {
        val entities = WithdrawsEntity.find { Withdraws.userId eq userId }.toList()

        WithdrawResponse.fromEntities(entities)
    }

    override suspend fun findByUser(userId: Int): WithdrawResponse = databaseManager.dbQuery {
         WithdrawsEntity.find { Withdraws.userId eq userId }.limit(1).firstOrNull()
             ?.let { WithdrawResponse.fromEntity(it) }
             ?: error("Withdraw not found for user $userId")
    }

    override suspend fun create(input: CreateWithdrawRequest): WithdrawResponse = databaseManager.dbQuery {
        val user = UsersEntity.findById(input.userId) ?: error("User not found")

        val entity=  WithdrawsEntity.new {
            userId = EntityID(input.userId, Users)
            withdrawAmount = input.withdrawAmount
            withdrawTime = input.withdrawTime
        }

        WithdrawResponse.fromEntity(entity)
    }

    override suspend fun update(input: UpdateWithdrawRequest): WithdrawResponse = databaseManager.dbQuery {
        val withdraw = WithdrawsEntity.findById(input.withdrawId)
            ?: throw IllegalArgumentException("Withdraw not found")

        val entity = withdraw.apply {
            withdrawAmount = input.withdrawAmount
            withdrawTime = input.withdrawTime
            updatedAt = java.time.Instant.now()
        }

        WithdrawResponse.fromEntity(entity)
    }

    override suspend fun delete(id: Int) {
        databaseManager.dbQuery {
            WithdrawsEntity.findById(id)?.delete()
        }
    }
}