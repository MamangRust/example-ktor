package com.sanedge.domain.requests.topup

data class CreateTopupRequest(
    val userId: Int,
    val topupNo: String,
    val topupAmount: Int,
    val topupMethod: String
) {
    companion object {
        private val validPaymentMethods = setOf(
            "alfamart", "indomart", "lawson", "dana", "ovo", "gopay", "linkaja", "jenius",
            "fastpay", "kudo", "bri", "mandiri", "bca", "bni", "bukopin", "e-banking", "visa",
            "mastercard", "discover", "american express", "paypal"
        )
    }

    init {
        require(topupAmount >= 50000) { "Topup amount must not exceed 50000" }
        require(topupMethod.lowercase() in validPaymentMethods) { "Invalid payment method: $topupMethod" }
    }
}