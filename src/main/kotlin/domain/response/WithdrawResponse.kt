package com.sanedge.domain.response

import com.sanedge.model.WithdrawsEntity
import java.time.LocalDateTime

data class WithdrawResponse(
    val withdrawId: Int,
    val userId: Int,
    val withdrawAmount: Int,
    val withdrawTime: LocalDateTime
) {
    companion object {
        fun fromEntity(entity: WithdrawsEntity): WithdrawResponse =
            WithdrawResponse(
                withdrawId = entity.id.value,
                userId = entity.userId.value,
                withdrawAmount = entity.withdrawAmount,
                withdrawTime = entity.withdrawTime
            )

        fun fromEntities(entities: List<WithdrawsEntity>): List<WithdrawResponse> =
            entities.map { fromEntity(it) }
    }
}