package com.sanedge.domain.requests.auth

data class LoginRequest(
    val email: String,
    val password: String
) {
    init {
        require(email.length <= 50) { "Email must not exceed 50 characters" }
        require(password.length >= 6) { "Password must be at least 6 characters" }
        require(email.matches(Regex("""^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$"""))) { "Invalid email format" }
    }
}