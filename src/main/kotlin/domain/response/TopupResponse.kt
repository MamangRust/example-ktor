package com.sanedge.domain.response

import com.sanedge.model.TopupsEntity
import java.time.LocalDateTime

data class TopupResponse(
    val topupId: Int,
    val userId: Int,
    val topupAmount: Int,
    val topupMethod: String,
    val topupTime: LocalDateTime
) {
    companion object {
        fun fromEntity(entity: TopupsEntity): TopupResponse =
            TopupResponse(
                topupId = entity.id.value,
                userId = entity.userId.value,
                topupAmount = entity.topupAmount,
                topupMethod = entity.topupMethod,
                topupTime = entity.topupTime
            )

        fun fromEntities(entities: List<TopupsEntity>): List<TopupResponse> =
            entities.map { fromEntity(it) }
    }
}