package com.sanedge.repository

import com.sanedge.config.DatabaseManager
import com.sanedge.domain.requests.topup.CreateTopupRequest
import com.sanedge.domain.requests.topup.UpdateTopupAmount
import com.sanedge.domain.requests.topup.UpdateTopupRequest
import com.sanedge.domain.response.TopupResponse
import com.sanedge.model.Topups
import com.sanedge.model.TopupsEntity
import com.sanedge.model.Users
import com.sanedge.model.UsersEntity
import io.ktor.server.plugins.NotFoundException
import org.jetbrains.exposed.dao.id.EntityID
import java.time.LocalDateTime


interface ITopupRepository {
    suspend fun findAll(): List<TopupResponse>
    suspend fun findById(id: Int): TopupResponse
    suspend fun findByUsers(userId: Int): List<TopupResponse>
    suspend fun findByUser(userId: Int): TopupResponse
    suspend fun create(input: CreateTopupRequest): TopupResponse
    suspend fun update(input: UpdateTopupRequest): TopupResponse
    suspend fun updateAmount(input: UpdateTopupAmount): TopupResponse
    suspend fun delete(id: Int)
}

class TopupRepository(
    private val databaseManager: DatabaseManager
) : ITopupRepository {

    override suspend fun findAll(): List<TopupResponse> =
        databaseManager.dbQuery {
            val entities = TopupsEntity.all().toList()

            TopupResponse.fromEntities(entities)
        }

    override suspend fun findById(id: Int): TopupResponse =
        databaseManager.dbQuery {
            TopupsEntity.findById(id)
        }?.let {
            TopupResponse.fromEntity(it)
        } ?: throw NotFoundException("Topup dengan id $id tidak ditemukan")

    override suspend fun findByUsers(userId: Int): List<TopupResponse> =
        databaseManager.dbQuery {
            val entities = TopupsEntity.find { Topups.userId eq userId }.toList()

            TopupResponse.fromEntities(entities)
        }

    override suspend fun findByUser(userId: Int): TopupResponse =
        databaseManager.dbQuery {
            TopupsEntity.find { Topups.userId eq userId }.firstOrNull()
        }?.let {
            TopupResponse.fromEntity(it)
        } ?: throw NotFoundException("Topup untuk user $userId tidak ditemukan")


    override suspend fun create(input: CreateTopupRequest): TopupResponse =
        databaseManager.dbQuery {
            val user = UsersEntity.findById(input.userId) ?: error("User not found")

            val entity =  TopupsEntity.new {
                userId = EntityID(input.userId, Users)
                topupNo = input.topupNo
                topupAmount = input.topupAmount
                topupMethod = input.topupMethod
                topupTime = LocalDateTime.now()
            }

            TopupResponse.fromEntity(entity)
        }

    override suspend fun update(input: UpdateTopupRequest): TopupResponse =
        databaseManager.dbQuery {
            val entity = TopupsEntity.findById(input.topupId)
                ?: error("Topup not found")

            val user = UsersEntity.findById(input.userId)
                ?: error("User not found")

            entity.apply {
                userId = EntityID(input.userId, Users)
                topupAmount = input.topupAmount
                topupMethod = input.topupMethod
                updatedAt = java.time.Instant.now()
            }
        }.let { TopupResponse.fromEntity(it) }

    override suspend fun updateAmount(input: UpdateTopupAmount): TopupResponse =
        databaseManager.dbQuery {
            val entity = TopupsEntity.findById(input.topupId)
                ?: error("Topup not found")

            entity.apply {
                topupAmount = input.topupAmount
                updatedAt = java.time.Instant.now()
            }
        }.let { TopupResponse.fromEntity(it) }


    override suspend fun delete(id: Int) {
        databaseManager.dbQuery {
            TopupsEntity.findById(id)?.delete()
        }
    }
}