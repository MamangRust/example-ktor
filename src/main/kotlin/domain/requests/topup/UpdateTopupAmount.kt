package com.sanedge.domain.requests.topup

data class UpdateTopupAmount(
    val topupId: Int,
    val topupAmount: Int
) {
    init {
        require(topupId > 0) { "Top-up ID must be a positive integer" }
        require(topupAmount >= 50000) { "Top-up amount must be greater than or equal to 50000" }
    }
}
