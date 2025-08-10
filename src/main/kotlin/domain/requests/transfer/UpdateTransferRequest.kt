package com.sanedge.domain.requests.transfer

data class UpdateTransferRequest(
    val transferId: Int,
    val transferFrom: Int,
    val transferTo: Int,
    val transferAmount: Int
) {
    init {
        require(transferAmount >= 50000) { "Transfer amount must be less than 50000" }
    }
}