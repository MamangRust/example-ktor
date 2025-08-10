package com.sanedge.domain.response

import com.sanedge.model.TransferEntity
import java.time.LocalDateTime


data class TransferResponse(
    val transferId: Int,
    val transferFrom: Int,
    val transferTo: Int,
    val transferAmount: Int,
    val transferTime: LocalDateTime
) {
    companion object {
        fun fromEntity(entity: TransferEntity): TransferResponse =
            TransferResponse(
                transferId = entity.id.value,
                transferFrom = entity.transferFrom.value,
                transferTo = entity.transferTo.value,
                transferAmount = entity.transferAmount,
                transferTime = entity.transferTime
            )

        fun fromEntities(entities: List<TransferEntity>): List<TransferResponse> =
            entities.map { fromEntity(it) }
    }
}
