package com.sanedge.domain.requests.withdraw

import java.time.LocalDateTime


data class CreateWithdrawRequest(
    val userId: Int,
    val withdrawAmount: Int,
    val withdrawTime: LocalDateTime
) {
    init {
        require(withdrawAmount >= 50000) { "Withdraw amount must be less than 50000" }
    }
}
