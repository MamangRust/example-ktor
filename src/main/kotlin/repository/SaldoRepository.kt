package com.sanedge.repository

import com.sanedge.config.DatabaseManager
import com.sanedge.domain.requests.saldo.CreateSaldoRequest
import com.sanedge.domain.requests.saldo.UpdateSaldoBalanceRequest
import com.sanedge.domain.requests.saldo.UpdateSaldoRequest
import com.sanedge.domain.requests.saldo.UpdateSaldoWithdraw
import com.sanedge.domain.requests.transfer.UpdateTransferAmountRequest
import com.sanedge.domain.requests.transfer.UpdateTransferRequest
import com.sanedge.domain.response.SaldoResponse
import com.sanedge.domain.response.TransferResponse
import com.sanedge.model.Saldo
import com.sanedge.model.SaldosEntity
import com.sanedge.model.TransferEntity
import com.sanedge.model.Users
import com.sanedge.model.UsersEntity
import io.ktor.server.plugins.NotFoundException
import org.h2.engine.User
import org.jetbrains.exposed.dao.id.EntityID
import java.time.Instant

interface ISaldoRepository{
    suspend fun findAll(): List<SaldoResponse>
    suspend fun findById(id: Int): SaldoResponse
    suspend fun findByUsersId(id: Int): List<SaldoResponse>
    suspend fun findByUserId(id: Int): SaldoResponse?
    suspend fun create(input: CreateSaldoRequest): SaldoResponse
    suspend fun update(input: UpdateSaldoRequest): SaldoResponse
    suspend fun updateBalance(input: UpdateSaldoBalanceRequest): SaldoResponse

    suspend fun updateSaldoWithDraw(input: UpdateSaldoWithdraw): SaldoResponse
    suspend fun delete(id: Int)
}

class SaldoRepository(private val databaseManager: DatabaseManager): ISaldoRepository {
    override suspend fun findAll(): List<SaldoResponse> =
        databaseManager.dbQuery {
            val entities = SaldosEntity.all().toList()

            SaldoResponse.fromEntities(entities)
        }


    override suspend fun findById(id: Int): SaldoResponse =
        databaseManager.dbQuery {
            SaldosEntity.findById(id)
                ?: throw IllegalArgumentException("Saldo with id=$id not found")
        }.let { SaldoResponse.fromEntity(it) }

    override suspend fun findByUsersId(id: Int): List<SaldoResponse> =
        databaseManager.dbQuery {
            val entities = SaldosEntity.find { Saldo.userId eq id }.toList()

            SaldoResponse.fromEntities(entities)
        }

    override suspend fun findByUserId(id: Int): SaldoResponse? =
        databaseManager.dbQuery {
            SaldosEntity.find { Saldo.userId eq id }
                .firstOrNull()
                ?.let { SaldoResponse.fromEntity(it) }
        }


    override suspend fun create(input: CreateSaldoRequest): SaldoResponse =
        databaseManager.dbQuery {
            if (UsersEntity.findById(input.userId) == null) {
                error("User not found")
            }

            val entity = SaldosEntity.new {
                userId = EntityID(input.userId, Users)
                totalBalance = input.totalBalance
            }


            SaldoResponse.fromEntity(entity)
        }


    override suspend fun update(input: UpdateSaldoRequest): SaldoResponse = databaseManager.dbQuery {
        val saldo = SaldosEntity.findById(input.saldoId)
            ?: error("Saldo not found")

        val user = UsersEntity.findById(input.userId)
            ?: error("User not found")

        saldo.userId = EntityID(input.userId, Users)
        saldo.totalBalance = input.totalBalance
        saldo.withdrawAmount = input.withdrawAmount ?: 0
        saldo.withdrawTime = input.withdrawTime


        SaldoResponse.fromEntity(saldo)
    }


    override suspend fun updateBalance(input: UpdateSaldoBalanceRequest): SaldoResponse =
        databaseManager.dbQuery {
            val saldo = SaldosEntity.find { Saldo.userId eq input.userId }
                .firstOrNull()
                ?: throw IllegalArgumentException("Saldo not found")

            saldo.totalBalance = input.totalBalance

            SaldoResponse.fromEntity(saldo)
        }



    override suspend fun updateSaldoWithDraw(input: UpdateSaldoWithdraw): SaldoResponse =
        databaseManager.dbQuery {
            val saldo = SaldosEntity
                .find { Saldo.userId eq input.userId }
                .firstOrNull()
                ?: error("Saldo untuk user ${input.userId} tidak ditemukan")

            val withdrawAmount = input.withdrawAmount

            if (saldo.totalBalance < withdrawAmount) {
                throw Exception("Insufficient balance")
            }

            saldo.totalBalance -= withdrawAmount
            saldo.withdrawAmount = withdrawAmount
            saldo.withdrawTime = input.withdrawTime

            SaldoResponse.fromEntity(saldo)
        }


    override suspend fun delete(id: Int) =
        databaseManager.dbQuery {
            val entity = SaldosEntity.findById(id) ?: error("User not found")
            entity.delete()
        }
}
