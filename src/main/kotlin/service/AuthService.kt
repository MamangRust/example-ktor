package com.sanedge.service

import com.sanedge.config.LOGGER
import com.sanedge.domain.requests.auth.LoginRequest
import com.sanedge.domain.requests.auth.RegisterRequest
import com.sanedge.domain.requests.user.CreateUserRequest
import com.sanedge.domain.response.ApiResponse
import com.sanedge.domain.response.UserResponse
import com.sanedge.repository.IUserRepository
import com.sanedge.security.JwtProvider
import com.sanedge.utilities.PasswordEncoder
import com.sanedge.utilities.randomVcc

interface IAuthService {
    suspend fun registerUser(input: RegisterRequest): ApiResponse<UserResponse>
    suspend fun loginUser(input: LoginRequest): ApiResponse<String>
    suspend fun getMe(userId: Int): ApiResponse<UserResponse>
}

class AuthService(
        private val userRepository: IUserRepository,
        private val hashing: PasswordEncoder,
        private val jwtConfig: JwtProvider
) : IAuthService {

    override suspend fun registerUser(input: RegisterRequest): ApiResponse<UserResponse> {
        LOGGER.info("Attempting to register user", "email" to input.email)

        return try {
            if (userRepository.findByEmailExists(input.email)) {
                LOGGER.error("Email already exists", "email" to input.email)
                return ApiResponse.error("Email already exists.")
            }

            val hashedPassword = hashing.hashPassword(input.password)
            val nocTransfer = randomVcc()

            val createUserRequest =
                    CreateUserRequest(
                            firstname = input.firstname,
                            lastname = input.lastname,
                            email = input.email,
                            password = hashedPassword,
                            nocTransfer = nocTransfer
                    )

            LOGGER.info("Creating user in repository", "email" to input.email)
            val newUser = userRepository.CreateUser(createUserRequest)

            LOGGER.info(
                    "User registered successfully",
                    "userId" to newUser.userId,
                    "email" to input.email
            )
            ApiResponse.success("User registered successfully.", newUser)
        } catch (e: Exception) {
            LOGGER.error("Unexpected error during registration", e)
            ApiResponse.error("Internal Server Error.")
        }
    }

    override suspend fun loginUser(input: LoginRequest): ApiResponse<String> {
        LOGGER.info("Attempting to login user", "email" to input.email)

        return try {
            val user =
                    userRepository.findByEmail(input.email)
                            ?: return ApiResponse.error<String>("Invalid credentials.").also {
                                LOGGER.error("User not found", "email" to input.email)
                            }

            if (!hashing.comparePassword(input.password, user.password)) {
                LOGGER.error("Invalid credentials", "email" to input.email)
                return ApiResponse.error("Invalid credentials.")
            }

            val token = jwtConfig.createJWT(user.id.value.toString())
            LOGGER.info(
                    "User logged in successfully",
                    "userId" to user.id.value,
                    "email" to input.email
            )

            ApiResponse.success("Login successful.", token)
        } catch (e: Exception) {
            LOGGER.error("Unexpected error during login", e)
            ApiResponse.error("Internal Server Error.")
        }
    }

    override suspend fun getMe(userId: Int): ApiResponse<UserResponse> {
        LOGGER.info("Fetching profile for user", "userId" to userId)

        return try {
            val user = userRepository.findById(userId)

            if (user == null) {
                LOGGER.error("User not found", "userId" to userId)
                return ApiResponse.error("User not found.")
            }

            LOGGER.info("Profile retrieved successfully", "userId" to userId)
            ApiResponse.success("Profile retrieved successfully.", user)
        } catch (e: Exception) {
            LOGGER.error("Unexpected error while fetching profile", "userId" to userId, e)
            ApiResponse.error("Failed to retrieve profile.")
        }
    }
}
