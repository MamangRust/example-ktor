package com.sanedge.domain.requests.auth

data class RegisterRequest(
    val firstname: String,
    val lastname: String,
    val email: String,
    val password: String,
    val confirmPassword: String
){
    init {
        require(firstname.length <= 50) { "Firstname must not exceed 50 characters" }
        require(lastname.length <= 50) { "Lastname must not exceed 50 characters" }
        require(email.length <= 50) { "Email must not exceed 50 characters" }
        require(password.length >= 6) { "Password must be at least 6 characters" }
        require(confirmPassword.length >= 6) { "Confirm password must be at least 6 characters" }
        require(password == confirmPassword) { "Password and confirm password must match" }
        require(email.matches(Regex("""^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$"""))) { "Invalid email format" }
    }
}
