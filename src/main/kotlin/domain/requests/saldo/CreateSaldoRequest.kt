package com.sanedge.domain.requests.saldo

data class CreateSaldoRequest(
    val userId: Int,
    val totalBalance: Int
)
