package com.sanedge.service

import com.sanedge.config.LOGGER
import com.sanedge.domain.requests.saldo.CreateSaldoRequest
import com.sanedge.domain.requests.saldo.UpdateSaldoBalanceRequest
import com.sanedge.domain.requests.topup.CreateTopupRequest
import com.sanedge.domain.requests.topup.UpdateTopupAmount
import com.sanedge.domain.requests.topup.UpdateTopupRequest
import com.sanedge.domain.response.ApiResponse
import com.sanedge.domain.response.TopupResponse
import com.sanedge.repository.ISaldoRepository
import com.sanedge.repository.ITopupRepository
import com.sanedge.repository.IUserRepository
import io.ktor.server.plugins.NotFoundException

interface ITopupService {
    suspend fun getTopups(): ApiResponse<List<TopupResponse>>
    suspend fun getTopup(id: Int): ApiResponse<TopupResponse?>
    suspend fun getTopupUsers(userId: Int): ApiResponse<List<TopupResponse>?>
    suspend fun getTopupUser(userId: Int): ApiResponse<TopupResponse?>
    suspend fun createTopup(input: CreateTopupRequest): ApiResponse<TopupResponse>
    suspend fun updateTopup(input: UpdateTopupRequest): ApiResponse<TopupResponse>
    suspend fun deleteTopup(id: Int): ApiResponse<Unit>
}

class TopupService(
        private val topupRepository: ITopupRepository,
        private val userRepository: IUserRepository,
        private val saldoRepository: ISaldoRepository
) : ITopupService {
    override suspend fun getTopups(): ApiResponse<List<TopupResponse>> {
        return try {
            LOGGER.info("Retrieving all topups")
            val topups = topupRepository.findAll()
            LOGGER.info("Successfully retrieved ${topups.size} topups")
            ApiResponse.success("Topups retrieved successfully", topups)
        } catch (e: Exception) {
            LOGGER.error("Failed to fetch topups", e)
            ApiResponse.error("An unexpected error occurred. Please try again later.")
        }
    }

    override suspend fun getTopup(id: Int): ApiResponse<TopupResponse?> {
        return try {
            LOGGER.info("Fetching topup", "id" to id)

            val topup =
                    try {
                        topupRepository.findById(id)
                    } catch (e: NotFoundException) {
                        LOGGER.error("Topup not found", "id" to id)
                        return ApiResponse.error("Topup with id $id not found")
                    }

            LOGGER.info("Successfully retrieved topup", "id" to id)
            ApiResponse.success("Topup retrieved successfully", topup)
        } catch (e: Exception) {
            LOGGER.error("Error fetching topup", "id" to id, e)
            ApiResponse.error("An unexpected error occurred. Please try again later.")
        }
    }

    override suspend fun getTopupUsers(userId: Int): ApiResponse<List<TopupResponse>?> {
        return try {
            val user = userRepository.findById(userId)
            if (user == null) {
                LOGGER.error("User with id $userId not found")
                return ApiResponse.error("User with id $userId not found")
            }

            val topups = topupRepository.findByUsers(userId)
            if (topups.isEmpty()) {
                LOGGER.info("No topups found for user with id $userId")
                return ApiResponse.success("No topups found for user with id $userId", null)
            }

            LOGGER.info("Successfully retrieved topups for user with id $userId")
            ApiResponse.success("Success", topups)
        } catch (e: Exception) {
            LOGGER.error("Failed to fetch topups for user with id $userId", e)
            ApiResponse.error("An unexpected error occurred. Please try again later.")
        }
    }

    override suspend fun getTopupUser(userId: Int): ApiResponse<TopupResponse?> {
        return try {
            val user = userRepository.findById(userId)
            if (user == null) {
                LOGGER.error("User with id $userId not found")
                return ApiResponse.error("User with id $userId not found")
            }

            val topup = topupRepository.findByUser(userId)
            if (topup == null) {
                LOGGER.info("No topup found for user with id $userId")
                return ApiResponse.error("Topup with user id $userId not found")
            }

            LOGGER.info("Successfully retrieved topup for user with id $userId")
            ApiResponse.success("Success", topup)
        } catch (e: Exception) {
            LOGGER.error("Failed to fetch topup for user with id $userId", e)
            ApiResponse.error("An unexpected error occurred. Please try again later.")
        }
    }

    override suspend fun createTopup(input: CreateTopupRequest): ApiResponse<TopupResponse> {
        return try {
            val user =
                    try {
                        userRepository.findById(input.userId)
                    } catch (e: NotFoundException) {
                        LOGGER.error("User with id ${input.userId} not found")
                        return ApiResponse.error("User with id ${input.userId} not found")
                    }

            LOGGER.info("User found, proceeding with topup creation", "userId" to input.userId)

            val topup =
                    try {
                        topupRepository.create(input).also {
                            LOGGER.info(
                                    "Topup created",
                                    "userId" to user.userId,
                                    "amount" to it.topupAmount
                            )
                        }
                    } catch (e: Exception) {
                        LOGGER.error("Error creating topup", "userId" to input.userId, e)
                        return ApiResponse.error("Failed to create topup")
                    }

            try {
                val saldo = saldoRepository.findByUserId(input.userId)
                if (saldo != null) {
                    val newBalance = saldo.totalBalance + topup.topupAmount
                    saldoRepository.updateBalance(
                            UpdateSaldoBalanceRequest(newBalance, input.userId)
                    )
                    LOGGER.info(
                            "Saldo updated",
                            "userId" to input.userId,
                            "newBalance" to newBalance
                    )
                } else {
                    saldoRepository.create(CreateSaldoRequest(input.userId, topup.topupAmount))
                    LOGGER.info(
                            "Initial saldo created",
                            "userId" to input.userId,
                            "balance" to topup.topupAmount
                    )
                }
            } catch (e: Exception) {
                LOGGER.error("Failed to update/create saldo", "userId" to input.userId, e)
                topupRepository.delete(topup.topupId)
                return ApiResponse.error("Failed to update/create saldo for user ${input.userId}")
            }

            LOGGER.info("Topup successfully created and saldo updated", "userId" to input.userId)
            ApiResponse.success("Topup created successfully", topup)
        } catch (e: Exception) {
            LOGGER.error("Error processing topup", "userId" to input.userId, e)
            ApiResponse.error("An unexpected error occurred while creating topup")
        }
    }

    override suspend fun updateTopup(input: UpdateTopupRequest): ApiResponse<TopupResponse> {
        return try {
            LOGGER.info("Validating input", "userId" to input.userId, "topupId" to input.topupId)

            val user =
                    try {
                        userRepository.findById(input.userId)
                    } catch (e: NotFoundException) {
                        LOGGER.error("User not found", "userId" to input.userId)
                        return ApiResponse.error("User with id ${input.userId} not found")
                    }

            val existingTopup =
                    try {
                        topupRepository.findById(input.topupId)
                    } catch (e: NotFoundException) {
                        LOGGER.error("Topup not found", "topupId" to input.topupId)
                        return ApiResponse.error("Topup with id ${input.topupId} not found")
                    }

            LOGGER.info("Topup found", "topupId" to input.topupId)

            val diff = input.topupAmount - existingTopup.topupAmount
            LOGGER.info("Calculating topup difference", "diff" to diff)

            try {
                topupRepository.updateAmount(UpdateTopupAmount(input.topupId, input.topupAmount))

                LOGGER.info(
                        "Topup amount updated",
                        "topupId" to input.topupId,
                        "newAmount" to input.topupAmount
                )
            } catch (e: Exception) {
                LOGGER.error("Failed to update topup amount", e)
                return ApiResponse.error("Failed to update topup amount")
            }

            val saldo =
                    try {
                        saldoRepository.findByUserId(input.userId) ?: throw NotFoundException()
                    } catch (e: NotFoundException) {
                        LOGGER.error("Saldo not found for user_id: ${input.userId}")
                        return ApiResponse.error<TopupResponse>(
                                "Saldo for user ${input.userId} not found"
                        )
                    }

            val newBalance = saldo.totalBalance + diff
            try {
                saldoRepository.updateBalance(UpdateSaldoBalanceRequest(newBalance, input.userId))
                LOGGER.info("Saldo updated", "userId" to input.userId, "newBalance" to newBalance)
            } catch (e: Exception) {
                LOGGER.error("Failed to update saldo", e)
                return ApiResponse.error("Failed to update saldo")
            }

            val updatedTopup =
                    try {
                        topupRepository.findById(input.topupId)
                    } catch (e: NotFoundException) {
                        LOGGER.error("Updated topup not found", "topupId" to input.topupId)
                        return ApiResponse.error("Updated topup not found")
                    }

            ApiResponse.success("Topup updated successfully", updatedTopup)
        } catch (e: Exception) {
            LOGGER.error("Unexpected error during topup update", e)
            ApiResponse.error("Unexpected error during topup update")
        }
    }

    override suspend fun deleteTopup(id: Int): ApiResponse<Unit> {
        return try {
            val user =
                    try {
                        userRepository.findById(id)
                    } catch (e: NotFoundException) {
                        LOGGER.error("User not found: $id")
                        return ApiResponse.error("User with id $id not found")
                    }

            val topup =
                    try {
                        topupRepository.findByUser(id)
                    } catch (e: NotFoundException) {
                        LOGGER.error("Topup not found for user $id")
                        return ApiResponse.error("Topup with user id $id not found")
                    }

            try {
                topupRepository.delete(topup.topupId)
                LOGGER.info("Topup deleted successfully", "id" to id)
                ApiResponse.success("Topup deleted successfully", null)
            } catch (e: Exception) {
                LOGGER.error("Failed to delete topup", "id" to id, e)
                ApiResponse.error("Failed to delete topup for id $id")
            }
        } catch (e: Exception) {
            LOGGER.error("Failed to delete topup", "id" to id, e)
            ApiResponse.error("Failed to delete topup for id $id")
        }
    }
}
