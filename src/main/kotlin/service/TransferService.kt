package com.sanedge.service

import com.sanedge.config.LOGGER
import com.sanedge.domain.requests.saldo.UpdateSaldoBalanceRequest
import com.sanedge.domain.requests.transfer.CreateTransferRequest
import com.sanedge.domain.requests.transfer.UpdateTransferRequest
import com.sanedge.domain.response.ApiResponse
import com.sanedge.domain.response.TransferResponse
import com.sanedge.repository.ISaldoRepository
import com.sanedge.repository.ITransferRepository
import com.sanedge.repository.IUserRepository
import io.ktor.server.plugins.NotFoundException

interface ITransferService {
    suspend fun getTransfers(): ApiResponse<List<TransferResponse>>
    suspend fun getTransfer(id: Int): ApiResponse<TransferResponse?>
    suspend fun getTransferUsers(userId: Int): ApiResponse<List<TransferResponse>?>
    suspend fun getTransferUser(userId: Int): ApiResponse<TransferResponse?>
    suspend fun createTransfer(input: CreateTransferRequest): ApiResponse<TransferResponse>
    suspend fun updateTransfer(input: UpdateTransferRequest): ApiResponse<TransferResponse>
    suspend fun deleteTransfer(id: Int): ApiResponse<Unit>
}

class TransferService(
        private val transferRepository: ITransferRepository,
        private val userRepository: IUserRepository,
        private val saldoRepository: ISaldoRepository
) : ITransferService {

    override suspend fun getTransfers(): ApiResponse<List<TransferResponse>> {
        return try {
            LOGGER.info("Retrieving all transfers")
            val transfers = transferRepository.findAll()
            LOGGER.info("Successfully retrieved ${transfers.size} transfers")
            ApiResponse.success("Transfers retrieved successfully", transfers)
        } catch (e: Exception) {
            LOGGER.error("Failed to retrieve transfers", e)
            ApiResponse.error("Failed to retrieve transfers")
        }
    }

    override suspend fun getTransfer(id: Int): ApiResponse<TransferResponse?> {
        return try {
            LOGGER.info("Retrieving transfer with id $id")
            val transfer =
                    try {
                        transferRepository.findById(id)
                    } catch (e: NotFoundException) {
                        LOGGER.error("Transfer not found: $id")
                        return ApiResponse.error("Transfer with id $id not found")
                    }

            LOGGER.info("Successfully retrieved transfer with id $id")
            ApiResponse.success("Transfer retrieved successfully", transfer)
        } catch (e: Exception) {
            LOGGER.error("Failed to retrieve transfer with id $id", e)
            ApiResponse.error("Failed to retrieve transfer with id $id")
        }
    }

    override suspend fun getTransferUsers(userId: Int): ApiResponse<List<TransferResponse>?> {
        return try {
            LOGGER.info("Retrieving transfers for user with id $userId")

            val user =
                    try {
                        userRepository.findById(userId)
                    } catch (e: Exception) {
                        LOGGER.error("User with id $userId not found", e)
                        return ApiResponse.error("User with id $userId not found")
                    }

            val transfers =
                    try {
                        transferRepository.findByUsers(userId)
                    } catch (e: Exception) {
                        LOGGER.error("Failed to retrieve transfers for user $userId", e)
                        return ApiResponse.error("Failed to retrieve transfers for user $userId")
                    }

            LOGGER.info("Successfully retrieved ${transfers.size} transfers for user $userId")
            ApiResponse.success("Transfers retrieved successfully", transfers)
        } catch (e: Exception) {
            LOGGER.error("Failed to retrieve transfers for user $userId", e)
            ApiResponse.error("Failed to retrieve transfers for user $userId")
        }
    }

    override suspend fun getTransferUser(userId: Int): ApiResponse<TransferResponse?> {
        return try {
            LOGGER.info("Retrieving transfer for user with id $userId")
            val user =
                    try {
                        userRepository.findById(userId)
                    } catch (e: Exception) {
                        LOGGER.error("User with id $userId not found", e)
                        return ApiResponse.error("User with id $userId not found")
                    }
            val transfer =
                    try {
                        transferRepository.findByUser(userId)
                    } catch (e: Exception) {
                        LOGGER.error("Failed to retrieve transfer for user $userId", e)
                        return ApiResponse.error("Failed to retrieve transfer for user $userId")
                    }

            ApiResponse.success("Transfer retrieved successfully", transfer)
        } catch (e: Exception) {
            LOGGER.error("Failed to retrieve transfer for user $userId", e)
            ApiResponse.error("Failed to retrieve transfer for user $userId")
        }
    }

    override suspend fun createTransfer(
            input: CreateTransferRequest
    ): ApiResponse<TransferResponse> {
        return try {
            var sender =
                    try {
                        userRepository.findById(input.transferFrom)
                    } catch (e: Exception) {
                        LOGGER.error("User with id ${input.transferFrom} not found", e)
                        return ApiResponse.error<TransferResponse>(
                                "User with id ${input.transferFrom} not found"
                        )
                    }
            var receiver =
                    try {
                        userRepository.findById(input.transferTo) ?: throw NotFoundException()
                    } catch (e: Exception) {
                        LOGGER.error("User with id ${input.transferTo} not found", e)
                        return ApiResponse.error<TransferResponse>(
                                "User with id ${input.transferTo} not found"
                        )
                    }

            val senderSaldo =
                    try {
                        saldoRepository.findByUserId(input.transferFrom)
                                ?: throw NotFoundException()
                    } catch (e: Exception) {
                        LOGGER.error("Saldo with User id ${input.transferFrom} not found", e)
                        return ApiResponse.error<TransferResponse>(
                                "Saldo with User id ${input.transferFrom} not found"
                        )
                    }

            if (senderSaldo.totalBalance < input.transferAmount) {
                return ApiResponse.error<TransferResponse>("Insufficient balance for sender").also {
                    LOGGER.error("Insufficient balance for sender ${input.transferFrom}")
                }
            }

            val transfer = transferRepository.create(input)
            LOGGER.info("Transfer created with ID: ${transfer.transferId}")

            val newSenderBalance = senderSaldo.totalBalance - input.transferAmount
            val senderUpdate = UpdateSaldoBalanceRequest(newSenderBalance, input.transferFrom)

            try {
                saldoRepository.updateBalance(senderUpdate)
                LOGGER.info("Sender balance updated")
            } catch (e: Exception) {
                LOGGER.error("Failed to update sender's balance: ${e.message}")
                transferRepository.delete(transfer.transferId)
                return ApiResponse.error("Failed to update sender's balance")
            }

            val receiverSaldo =
                    try {
                        saldoRepository.findByUserId(input.transferTo) ?: throw NotFoundException()
                    } catch (e: NotFoundException) {
                        LOGGER.error("Saldo not found for receiver: ${input.transferTo}")
                        return ApiResponse.error<TransferResponse>("Saldo for receiver not found")
                    }

            val newReceiverBalance = receiverSaldo.totalBalance + input.transferAmount
            val receiverUpdate = UpdateSaldoBalanceRequest(newReceiverBalance, input.transferTo)

            try {
                saldoRepository.updateBalance(receiverUpdate)
                LOGGER.info("Receiver balance updated")
            } catch (e: Exception) {
                LOGGER.error("Failed to update receiver's balance: ${e.message}")

                saldoRepository.updateBalance(
                        UpdateSaldoBalanceRequest(senderSaldo.totalBalance, input.transferFrom)
                )
                transferRepository.delete(transfer.transferId)

                return ApiResponse.error("Failed to update receiver's balance")
            }

            ApiResponse.success("Transfer created successfully", transfer)
        } catch (e: Exception) {
            LOGGER.error("Failed to create transfer: ${e.message}", e)
            ApiResponse.error("Failed to create transfer")
        }
    }

    override suspend fun updateTransfer(
            input: UpdateTransferRequest
    ): ApiResponse<TransferResponse> {
        return try {
            val transfer =
                    try {
                        transferRepository.findById(input.transferId)
                    } catch (e: NotFoundException) {
                        LOGGER.error("Transfer not found: ${input.transferId}")
                        return ApiResponse.error("Transfer with id ${input.transferId} not found")
                    }

            val amountDiff = input.transferAmount - transfer.transferAmount

            val senderSaldo =
                    try {
                        saldoRepository.findByUserId(transfer.transferFrom)
                                ?: throw NotFoundException()
                    } catch (e: NotFoundException) {
                        LOGGER.error("Saldo not found for sender: ${transfer.transferFrom}")
                        return ApiResponse.error<TransferResponse>("Saldo for sender not found")
                    }

            val newSenderBalance = senderSaldo.totalBalance - amountDiff
            if (newSenderBalance < 0) {
                return ApiResponse.error<TransferResponse>("Insufficient balance for sender").also {
                    LOGGER.error("Insufficient balance after update")
                }
            }

            try {
                saldoRepository.updateBalance(
                        UpdateSaldoBalanceRequest(newSenderBalance, input.transferFrom)
                )
                LOGGER.info("Sender balance updated after transfer change")
            } catch (e: Exception) {
                LOGGER.error("Failed to update sender's balance: ${e.message}")
                return ApiResponse.error("Failed to update sender's saldo")
            }

            val receiverSaldo =
                    try {
                        saldoRepository.findByUserId(transfer.transferTo)
                                ?: throw NotFoundException()
                    } catch (e: NotFoundException) {
                        LOGGER.error("Saldo not found for receiver: ${transfer.transferTo}")
                        return ApiResponse.error<TransferResponse>("Saldo for receiver not found")
                    }

            val newReceiverBalance = receiverSaldo.totalBalance + amountDiff

            try {
                saldoRepository.updateBalance(
                        UpdateSaldoBalanceRequest(newReceiverBalance, input.transferTo)
                )
                LOGGER.info("Receiver balance updated after transfer change")
            } catch (e: Exception) {
                LOGGER.error("Failed to update receiver's balance: ${e.message}")

                saldoRepository.updateBalance(
                        UpdateSaldoBalanceRequest(senderSaldo.totalBalance, input.transferFrom)
                )
                return ApiResponse.error("Failed to update receiver's saldo")
            }

            val updatedTransfer = transferRepository.update(input)
            ApiResponse.success("Transfer updated successfully", updatedTransfer)
        } catch (e: Exception) {
            LOGGER.error("Failed to update transfer: ${e.message}", e)
            ApiResponse.error("Failed to update transfer")
        }
    }

    override suspend fun deleteTransfer(id: Int): ApiResponse<Unit> {
        return try {
            val user =
                    try {
                        userRepository.findById(id)
                    } catch (e: NotFoundException) {
                        LOGGER.error("User not found: $id")
                        return ApiResponse.error("User with id $id not found")
                    }

            val transfer =
                    try {
                        transferRepository.findByUser(id)
                    } catch (e: NotFoundException) {
                        LOGGER.error("Transfer not found for user $id")
                        return ApiResponse.error("Transfer with user id $id not found")
                    }

            try {
                transferRepository.delete(transfer.transferId)
                LOGGER.info("Transfer deleted successfully for id: $id")
                ApiResponse.success("Transfer deleted successfully", null)
            } catch (e: Exception) {
                LOGGER.error("Failed to delete transfer for user id $id: ${e.message}")
                ApiResponse.error("Failed to delete transfer for user id $id")
            }
        } catch (e: Exception) {
            LOGGER.error("Failed to delete transfer: ${e.message}", e)
            ApiResponse.error("Failed to delete transfer")
        }
    }
}
