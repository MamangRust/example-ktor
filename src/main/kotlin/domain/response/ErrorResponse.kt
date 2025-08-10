package com.sanedge.domain.response


data class ErrorResponse(
    val status: String = "error",
    val message: String,
)
