package com.sanedge.domain.requests.saldo

import java.time.LocalDateTime

data class UpdateSaldoWithdraw(
    val userId: Int,
    val totalBalance: Int,
    val withdrawAmount: Int,
    val withdrawTime: LocalDateTime
)
