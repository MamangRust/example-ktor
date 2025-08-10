package com.sanedge.domain.requests.transfer

data class UpdateTransferAmountRequest(
    val transferId: Int,
    val transferAmount: Int
) {
    init {
        require(transferAmount < 50000) { "Transfer amount must be less than 50000" }
    }
}