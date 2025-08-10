package com.sanedge.service

import com.sanedge.config.LOGGER
import com.sanedge.domain.requests.saldo.CreateSaldoRequest
import com.sanedge.domain.requests.saldo.UpdateSaldoRequest
import com.sanedge.domain.response.ApiResponse
import com.sanedge.domain.response.SaldoResponse
import com.sanedge.repository.ISaldoRepository
import com.sanedge.repository.IUserRepository
import io.ktor.server.plugins.NotFoundException

interface ISaldoService {
    suspend fun getSaldos(): ApiResponse<List<SaldoResponse>>
    suspend fun getSaldo(id: Int): ApiResponse<SaldoResponse?>
    suspend fun getSaldosByUserId(userId: Int): ApiResponse<List<SaldoResponse>?>
    suspend fun getSaldoByUserId(userId: Int): ApiResponse<SaldoResponse?>
    suspend fun createSaldo(input: CreateSaldoRequest): ApiResponse<SaldoResponse>
    suspend fun updateSaldo(input: UpdateSaldoRequest): ApiResponse<SaldoResponse?>
    suspend fun deleteSaldo(id: Int): ApiResponse<Unit>
}

class SaldoService(
        private val userRepository: IUserRepository,
        private val saldoRepository: ISaldoRepository
) : ISaldoService {

    override suspend fun getSaldos(): ApiResponse<List<SaldoResponse>> {
        return try {
            val saldos = saldoRepository.findAll()
            ApiResponse.success("Saldos retrieved successfully", saldos)
        } catch (e: Exception) {
            LOGGER.error("Error retrieving saldos: ${e.message}", e)
            ApiResponse.error("An unexpected error occurred. Please try again later.")
        }
    }

    override suspend fun getSaldo(id: Int): ApiResponse<SaldoResponse?> {
        return try {
            val saldo =
                    try {
                        saldoRepository.findById(id)
                    } catch (e: NotFoundException) {
                        LOGGER.error("Saldo with id $id not found")
                        return ApiResponse.error("Saldo with id $id not found")
                    }
            ApiResponse.success("Saldo retrieved successfully", saldo)
        } catch (e: Exception) {
            LOGGER.error("Error retrieving saldo with id $id", e)
            ApiResponse.error("An unexpected error occurred. Please try again later.")
        }
    }

    override suspend fun getSaldosByUserId(userId: Int): ApiResponse<List<SaldoResponse>?> {
        return try {
            val user =
                    try {
                        userRepository.findById(userId)
                    } catch (e: NotFoundException) {
                        LOGGER.error("User with id $userId not found")
                        return ApiResponse.error("User with id $userId not found")
                    }

            val saldos = saldoRepository.findByUsersId(userId)

            val message =
                    if (saldos.isEmpty()) "No saldo found for user with id $userId" else "Success"
            ApiResponse.success(message, saldos)
        } catch (e: Exception) {
            LOGGER.error("Error retrieving saldo for user with id $userId", e)
            ApiResponse.error("An unexpected error occurred. Please try again later.")
        }
    }

    override suspend fun getSaldoByUserId(userId: Int): ApiResponse<SaldoResponse?> {
        return try {
            val user =
                    try {
                        userRepository.findById(userId)
                    } catch (e: NotFoundException) {
                        LOGGER.error("User with id $userId not found")
                        return ApiResponse.error("User with id $userId not found")
                    }

            val saldoData =
                    try {
                        saldoRepository.findByUserId(userId)
                    } catch (e: NotFoundException) {
                        LOGGER.error("Saldo with user id $userId not found")
                        return ApiResponse.error("Saldo with user id $userId not found")
                    }

            LOGGER.info("Saldo retrieved successfully for user with id $userId")
            ApiResponse.success("Saldo retrieved successfully", saldoData)
        } catch (e: Exception) {
            LOGGER.error("Error retrieving saldo for user with id $userId: ${e.message}", e)
            ApiResponse.error("Error retrieving saldo for user with id $userId")
        }
    }

    override suspend fun createSaldo(input: CreateSaldoRequest): ApiResponse<SaldoResponse> {
        return try {
            val user =
                    try {
                        userRepository.findById(input.userId)
                    } catch (e: NotFoundException) {
                        LOGGER.error("User with id ${input.userId} not found")
                        return ApiResponse.error("User with id ${input.userId} not found")
                    }

            val saldo = saldoRepository.create(input)
            LOGGER.info("Saldo created for user ${input.userId}, balance: ${input.totalBalance}")

            ApiResponse.success("Saldo created successfully", saldo)
        } catch (e: Exception) {
            LOGGER.error("Error creating saldo: ${e.message}", e)
            ApiResponse.error("An error occurred while creating saldo. Please try again later.")
        }
    }

    override suspend fun updateSaldo(input: UpdateSaldoRequest): ApiResponse<SaldoResponse?> {
        return try {
            val user =
                    try {
                        userRepository.findById(input.userId)
                    } catch (e: NotFoundException) {
                        LOGGER.error("User with id ${input.userId} not found")
                        return ApiResponse.error("User with id ${input.userId} not found")
                    }

            val existingSaldo =
                    try {
                        saldoRepository.findByUserId(input.userId)
                    } catch (e: NotFoundException) {
                        LOGGER.error("Saldo with user id ${input.userId} not found")
                        return ApiResponse.error("Saldo with user id ${input.userId} not found")
                    }

            val updatedSaldo = saldoRepository.update(input)
            LOGGER.info("Saldo updated successfully", "saldoId" to input.saldoId)

            ApiResponse.success("Saldo updated successfully", updatedSaldo)
        } catch (e: Exception) {
            LOGGER.error("Error updating saldo: ${e.message}", e)
            ApiResponse.error("An error occurred while updating saldo. Please try again later.")
        }
    }

    override suspend fun deleteSaldo(id: Int): ApiResponse<Unit> {
        return try {
            val user =
                    try {
                        userRepository.findById(id)
                    } catch (e: NotFoundException) {
                        LOGGER.error("User with id $id not found")
                        return ApiResponse.error("User with id $id not found")
                    }

            val existingSaldo = saldoRepository.findByUserId(id)

            if (existingSaldo == null) {
                LOGGER.error("Saldo with user id $id not found")
                return ApiResponse.error("Saldo with user id $id not found")
            }

            saldoRepository.delete(existingSaldo.saldoId)
            LOGGER.info("Saldo deleted successfully for user $id")

            ApiResponse.success("Saldo deleted successfully", null)
        } catch (e: Exception) {
            LOGGER.error("Unexpected error deleting saldo for id $id: ${e.message}", e)
            ApiResponse.error("An unexpected error occurred. Please try again later.")
        }
    }
}
