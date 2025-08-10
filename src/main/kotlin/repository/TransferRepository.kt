package com.sanedge.repository

import com.sanedge.config.DatabaseManager
import com.sanedge.domain.requests.transfer.CreateTransferRequest
import com.sanedge.domain.requests.transfer.UpdateTransferAmountRequest
import com.sanedge.domain.requests.transfer.UpdateTransferRequest
import com.sanedge.domain.response.TransferResponse
import com.sanedge.model.TransferEntity
import com.sanedge.model.Transfers
import com.sanedge.model.Users
import com.sanedge.model.UsersEntity
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.or
import java.time.Instant
import java.time.LocalDateTime


interface ITransferRepository {
    suspend fun findAll(): List<TransferResponse>
    suspend fun findById(id: Int): TransferResponse
    suspend fun findByUsers(userId: Int): List<TransferResponse>
    suspend fun findByUser(userId: Int): TransferResponse
    suspend fun create(input: CreateTransferRequest): TransferResponse
    suspend fun update(input: UpdateTransferRequest): TransferResponse
    suspend fun updateAmount(input: UpdateTransferAmountRequest): TransferResponse
    suspend fun delete(id: Int)
}

class TransferRepository(
    private val databaseManager:  DatabaseManager
) : ITransferRepository {

    override suspend fun findAll(): List<TransferResponse> = databaseManager.dbQuery {
        val entities = TransferEntity.all().toList()

        TransferResponse.fromEntities(entities)
    }

    override suspend fun findById(id: Int): TransferResponse =
        databaseManager.dbQuery {
            TransferEntity.findById(id)
                ?: error("Transfer with id $id not found")
        }.let { TransferResponse.fromEntity(it) }

    override suspend fun findByUsers(userId: Int): List<TransferResponse> = databaseManager.dbQuery {
        val entities = TransferEntity.find {
            (Transfers.transferFrom eq userId) or  (Transfers.transferTo eq userId)
        }.toList()

        TransferResponse.fromEntities(entities)
    }

    override suspend fun findByUser(userId: Int): TransferResponse =
        databaseManager.dbQuery {
            TransferEntity.find { Transfers.transferFrom eq userId }
                .firstOrNull()
                ?: error("Transfer not found for user $userId")
        }.let { TransferResponse.fromEntity(it) }


    override suspend fun create(input: CreateTransferRequest): TransferResponse = databaseManager.dbQuery {
        val user = UsersEntity.findById(input.transferFrom) ?: error("User not found")

        val entity = TransferEntity.new {
            transferFrom = EntityID(input.transferFrom, Users)
            transferTo = EntityID(input.transferTo, Users)
            transferAmount = input.transferAmount
            transferTime = LocalDateTime.now()
            createdAt = Instant.now()
            updatedAt = Instant.now()
        }

        TransferResponse.fromEntity(entity)
    }

    override suspend fun update(input: UpdateTransferRequest): TransferResponse = databaseManager.dbQuery {
        val transfer = TransferEntity.findById(input.transferId)
            ?: error("Transfer not found")

        val user = UsersEntity.findById(input.transferFrom) ?: error("User not found")

        transfer.transferFrom = EntityID(input.transferFrom, Users)
        transfer.transferTo = EntityID(input.transferTo, Users)
        transfer.transferAmount = input.transferAmount
        transfer.updatedAt = Instant.now()

        TransferResponse.fromEntity(transfer)
    }

    override suspend fun updateAmount(input: UpdateTransferAmountRequest): TransferResponse = databaseManager.dbQuery {
        val transfer = TransferEntity.findById(input.transferId)
            ?: throw IllegalArgumentException("Transfer not found")

        transfer.transferAmount = input.transferAmount
        transfer.updatedAt = Instant.now()

        TransferResponse.fromEntity(transfer)
    }

    override suspend fun delete(id: Int) {
        databaseManager.dbQuery {
            TransferEntity.findById(id)?.delete()
        }
    }
}