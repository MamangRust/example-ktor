package com.sanedge.domain.requests.user

data class CreateUserRequest(
    val firstname: String,
    val lastname: String,
    val email: String,
    val password: String,
    val nocTransfer: String? = null
) {
}