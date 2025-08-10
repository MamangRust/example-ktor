package com.sanedge.utilities

import at.favre.lib.crypto.bcrypt.BCrypt

interface PasswordEncoder {
    fun hashPassword(password: String): String
    fun comparePassword(plainPassword: String, hashedPassword: String): Boolean
}

class PasswordEncoderImpl : PasswordEncoder {
    override fun hashPassword(password: String): String =
        BCrypt.withDefaults().hashToString(12, password.toCharArray())

    override fun comparePassword(plainPassword: String, hashedPassword: String): Boolean =
        BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword).verified
}