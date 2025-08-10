package com.sanedge.service

import com.sanedge.config.LOGGER
import com.sanedge.domain.requests.saldo.UpdateSaldoBalanceRequest
import com.sanedge.domain.requests.saldo.UpdateSaldoWithdraw
import com.sanedge.domain.requests.withdraw.CreateWithdrawRequest
import com.sanedge.domain.requests.withdraw.UpdateWithdrawRequest
import com.sanedge.domain.response.ApiResponse
import com.sanedge.domain.response.WithdrawResponse
import com.sanedge.repository.ISaldoRepository
import com.sanedge.repository.IUserRepository
import com.sanedge.repository.IWithdrawRepository
import io.ktor.server.plugins.NotFoundException
import java.time.LocalDateTime

interface IWithdrawService {
    suspend fun getWithdraws(): ApiResponse<List<WithdrawResponse?>>
    suspend fun getWithdraw(id: Int): ApiResponse<WithdrawResponse?>
    suspend fun getWithdrawsByUser(userId: Int): ApiResponse<List<WithdrawResponse>?>

    suspend fun getWithdrawByUser(userId: Int): ApiResponse<WithdrawResponse?>
    suspend fun createWithdraw(input: CreateWithdrawRequest): ApiResponse<WithdrawResponse>
    suspend fun updateWithdraw(input: UpdateWithdrawRequest): ApiResponse<WithdrawResponse>
    suspend fun deleteWithdraw(id: Int): ApiResponse<Nothing?>
}

class WithdrawService(
        private val withdrawRepository: IWithdrawRepository,
        private val userRepository: IUserRepository,
        private val saldoRepository: ISaldoRepository
) : IWithdrawService {

    override suspend fun getWithdraws(): ApiResponse<List<WithdrawResponse?>> {
        return try {
            val withdrawals = withdrawRepository.findAll()
            if (withdrawals.isEmpty()) {
                LOGGER.warn("No withdrawals found.")
                ApiResponse.error(message = "No withdrawals found.")
            } else {
                LOGGER.info("Successfully retrieved all withdrawals.")
                ApiResponse.success(
                        data = withdrawals,
                        message = "Withdrawals retrieved successfully."
                )
            }
        } catch (e: Exception) {
            LOGGER.error("Failed to fetch withdrawals: ${e.message}", e)
            ApiResponse.error(message = "An unexpected error occurred. Please try again later.")
        }
    }

    override suspend fun getWithdraw(id: Int): ApiResponse<WithdrawResponse?> {
        return try {
            val withdraw = withdrawRepository.findById(id)
            if (withdraw != null) {
                LOGGER.info("Successfully retrieved withdrawal with ID: $id.")
                ApiResponse.success(data = withdraw, message = "Withdrawal retrieved successfully.")
            } else {
                LOGGER.error("Withdrawal with ID $id not found.")
                ApiResponse.error(message = "Withdrawal with ID $id not found.")
            }
        } catch (e: Exception) {
            LOGGER.error("Failed to retrieve withdrawal with ID $id: ${e.message}", e)
            ApiResponse.error(
                    message = "An unexpected error occurred. Please try again later.",
            )
        }
    }

    override suspend fun getWithdrawsByUser(userId: Int): ApiResponse<List<WithdrawResponse>?> {
        return try {
            val user =
                    try {
                        userRepository.findById(userId)
                    } catch (e: Exception) {
                        LOGGER.error("Error when fetching user with ID $userId: ${e.message}", e)
                        return ApiResponse.error(message = "Failed to fetch user with ID $userId.")
                    }

            val withdrawal =
                    try {
                        withdrawRepository.findByUsers(userId)
                    } catch (e: Exception) {
                        LOGGER.error(
                                "Error when fetching withdrawal for user with ID $userId: ${e.message}",
                                e
                        )
                        return ApiResponse.error(
                                message = "Failed to fetch withdrawal for user with ID $userId."
                        )
                    }

            LOGGER.info("Successfully retrieved withdrawals for user with ID $userId.")
            ApiResponse.success(data = withdrawal, message = "Withdrawals retrieved successfully.")
        } catch (e: Exception) {
            LOGGER.error("Failed to retrieve withdrawals for user with ID $userId: ${e.message}", e)
            ApiResponse.error(
                    message = "An unexpected error occurred. Please try again later.",
            )
        }
    }

    override suspend fun getWithdrawByUser(userId: Int): ApiResponse<WithdrawResponse?> {
        val user =
                try {
                    userRepository.findById(userId)
                } catch (e: Exception) {
                    LOGGER.error("Error when fetching user with ID $userId: ${e.message}", e)
                    return ApiResponse.error(message = "Failed to fetch user with ID $userId.")
                }

        val withdrawal =
                try {
                    withdrawRepository.findByUser(userId)
                } catch (e: Exception) {
                    LOGGER.error(
                            "Error when fetching withdrawal for user with ID $userId: ${e.message}",
                            e
                    )
                    return ApiResponse.error(
                            message = "Failed to fetch withdrawal for user with ID $userId."
                    )
                }

        if (withdrawal == null) {
            LOGGER.info("No withdrawal found for user with ID $userId.")
            return ApiResponse.error(message = "Withdrawal for user with ID $userId not found.")
        }

        LOGGER.info("Successfully retrieved withdrawal for user with ID $userId.")
        return ApiResponse.success(
                data = withdrawal,
                message = "Withdrawal retrieved successfully."
        )
    }

    override suspend fun createWithdraw(
            input: CreateWithdrawRequest
    ): ApiResponse<WithdrawResponse> {
        return try {
            LOGGER.info("Creating withdraw for user_id: ${input.userId}")

            val saldo =
                    try {
                        saldoRepository.findByUserId(input.userId)
                                ?: throw NotFoundException(
                                        "Saldo with user_id ${input.userId} not found"
                                )
                    } catch (e: Exception) {
                        LOGGER.error("Saldo with user_id ${input.userId} not found")
                        return ApiResponse.error<WithdrawResponse>(
                                "Saldo with user_id ${input.userId} not found"
                        )
                    }

            if (saldo.totalBalance < input.withdrawAmount) {
                LOGGER.error(
                        "Insufficient balance for user_id ${input.userId}. " +
                                "Attempted withdrawal: ${input.withdrawAmount}"
                )
                return ApiResponse.error("Insufficient balance")
            }

            LOGGER.info("User has sufficient balance for withdrawal")

            val newTotalBalance = saldo.totalBalance - input.withdrawAmount

            try {
                saldoRepository.updateSaldoWithDraw(
                        UpdateSaldoWithdraw(
                                userId = input.userId,
                                withdrawAmount = input.withdrawAmount,
                                withdrawTime = LocalDateTime.now(),
                                totalBalance = newTotalBalance
                        )
                )
                LOGGER.info(
                        "Saldo balance updated for user_id ${input.userId}. " +
                                "New balance: $newTotalBalance"
                )
            } catch (e: Exception) {
                LOGGER.error("Failed to update saldo balance: ${e.message}", e)
                return ApiResponse.error("Failed to update saldo balance: ${e.message}")
            }

            try {
                val withdrawRecord = withdrawRepository.create(input)
                LOGGER.info("Withdraw created successfully for user_id ${input.userId}")

                ApiResponse.success(
                        message = "Withdraw created successfully",
                        data = withdrawRecord
                )
            } catch (e: Exception) {
                LOGGER.error("Failed to create withdraw: ${e.message}", e)
                ApiResponse.error("Failed to create withdraw: ${e.message}")
            }
        } catch (e: Exception) {
            LOGGER.error(
                    "Unexpected error while creating withdraw for user_id ${input.userId}: ${e.message}",
                    e
            )
            ApiResponse.error("An unexpected error occurred. Please try again later.")
        }
    }

    override suspend fun updateWithdraw(
            input: UpdateWithdrawRequest
    ): ApiResponse<WithdrawResponse> {
        return try {
            val withdraw =
                    try {
                        withdrawRepository.findById(input.withdrawId)
                    } catch (e: Exception) {
                        LOGGER.error(
                                "Failed to get withdraw with id ${input.withdrawId}: ${e.message}",
                                e
                        )
                        return ApiResponse.error(
                                "Failed to get withdraw with id ${input.withdrawId}"
                        )
                    }

            val saldo =
                    try {
                        saldoRepository.findByUserId(input.userId)
                                ?: throw NotFoundException(
                                        "Saldo with user_id ${input.userId} not found"
                                )
                    } catch (e: Exception) {
                        LOGGER.error("Saldo with user_id ${input.userId} not found")
                        return ApiResponse.error<WithdrawResponse>(
                                "Saldo with user_id ${input.userId} not found"
                        )
                    }

            val newTotalBalance = saldo.totalBalance - input.withdrawAmount
            if (newTotalBalance < 0) {
                LOGGER.error(
                        """
                    Withdrawal failed - Insufficient balance |
                    user_id: ${input.userId} |
                    current_balance: ${saldo.totalBalance} |
                    withdrawal_amount: ${input.withdrawAmount} |
                    required_balance: ${input.withdrawAmount - saldo.totalBalance} more needed
                    """.trimIndent()
                )
                return ApiResponse.error("Insufficient balance")
            }

            val updatedWithdraw =
                    try {
                        withdrawRepository.update(input)
                    } catch (e: Exception) {
                        saldoRepository.updateBalance(
                                UpdateSaldoBalanceRequest(
                                        userId = input.userId,
                                        totalBalance = saldo.totalBalance
                                )
                        )
                        LOGGER.error(
                                "Rollback: Saldo reverted due to withdraw update failure: ${e.message}",
                                e
                        )
                        return ApiResponse.error(
                                "Rollback: Saldo reverted due to withdraw update failure"
                        )
                    }

            try {
                saldoRepository.updateSaldoWithDraw(
                        UpdateSaldoWithdraw(
                                userId = input.userId,
                                withdrawAmount = input.withdrawAmount,
                                withdrawTime = LocalDateTime.now(),
                                totalBalance = newTotalBalance
                        )
                )
            } catch (e: Exception) {
                LOGGER.error(
                        "Failed to update saldo balance after withdrawal update: ${e.message}",
                        e
                )
                return ApiResponse.error("Failed to update saldo balance after withdrawal update")
            }

            LOGGER.info("Withdraw updated successfully for withdraw_id ${input.withdrawId}")

            ApiResponse.success(message = "Withdraw updated successfully", data = updatedWithdraw)
        } catch (e: Exception) {
            LOGGER.error(
                    "Unexpected error while updating withdraw for withdraw_id ${input.withdrawId}: ${e.message}",
                    e
            )
            ApiResponse.error("Failed to update withdraw for withdraw_id ${input.withdrawId}")
        }
    }

    override suspend fun deleteWithdraw(id: Int): ApiResponse<Nothing?> {
        return try {
            val withdraw =
                    withdrawRepository.findById(id)
                            ?: return ApiResponse.error(
                                    message = "Withdraw with id $id not found.",
                            )

            withdrawRepository.delete(id)
            LOGGER.info("Withdraw deleted successfully for id: $id")
            ApiResponse.success(message = "Withdraw deleted successfully", data = null)
        } catch (e: Exception) {
            LOGGER.error("Failed to delete withdraw with id $id: ${e.message}", e)
            ApiResponse.error(message = "Failed to delete withdraw with id $id")
        }
    }
}
