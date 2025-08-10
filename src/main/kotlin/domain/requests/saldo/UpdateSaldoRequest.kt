package com.sanedge.domain.requests.saldo

import java.time.LocalDateTime

data class UpdateSaldoRequest(
    val saldoId: Int,
    val userId: Int,
    val totalBalance: Int,
    val withdrawAmount: Int? = null,
    val withdrawTime: LocalDateTime? = null
)
