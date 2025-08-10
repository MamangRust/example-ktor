package com.sanedge.domain.response

import com.sanedge.model.SaldosEntity
import java.time.LocalDateTime


data class SaldoResponse(
    val saldoId: Int,
    val totalBalance: Int,
    val withdrawAmount: Int?,
    val withdrawTime: LocalDateTime?
) {
    companion object {
        fun fromEntity(entity: SaldosEntity): SaldoResponse =
            SaldoResponse(
                saldoId = entity.id.value,
                totalBalance = entity.totalBalance,
                withdrawAmount = entity.withdrawAmount,
                withdrawTime = entity.withdrawTime
            )

        fun fromEntities(entities: List<SaldosEntity>): List<SaldoResponse> =
            entities.map { fromEntity(it) }
    }
}