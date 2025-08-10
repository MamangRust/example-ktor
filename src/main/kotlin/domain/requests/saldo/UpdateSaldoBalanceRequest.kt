package com.sanedge.domain.requests.saldo

data class UpdateSaldoBalanceRequest(
    val totalBalance: Int,
    val userId: Int
)
