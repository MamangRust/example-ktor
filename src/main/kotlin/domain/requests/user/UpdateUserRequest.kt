package com.sanedge.domain.requests.user

data class UpdateUserRequest(
    val id: Int? = null,
    val firstname: String? = null,
    val lastname: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirmPassword: String? = null
) {
    init {
        if (!password.isNullOrBlank() || !confirmPassword.isNullOrBlank()) {
            require(password == confirmPassword) { "Password and confirm password must match" }
        }
    }
}