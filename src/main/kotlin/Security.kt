package com.sanedge

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.sanedge.config.LOGGER
import com.sanedge.security.JwtProvider
import com.sanedge.security.JwtProvider.ISSUER
import com.sanedge.security.JwtProvider.toPublicKey
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.UserIdPrincipal
import io.ktor.server.auth.authentication
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.auth.principal
import java.security.interfaces.ECPublicKey



fun Application.configureSecurity() {
    val algorithm = Algorithm.ECDSA512(JwtProvider.hexEncodedPublicKey.toPublicKey() as ECPublicKey, null)
    authentication {
        jwt {
            verifier(
                JWT
                    .require(algorithm)
                    .withIssuer(ISSUER)
                    .build(),
            )
            validate { credential ->
                val subject = credential.subject
                LOGGER.info("Subject: $subject")
                if (credential.payload.issuer.equals(ISSUER) && subject != null) UserIdPrincipal(subject) else null
            }
        }
    }
}

fun ApplicationCall.userId() = principal<UserIdPrincipal>()?.name ?: error("No user ID found")

fun ApplicationCall.userIdOrNull() = principal<UserIdPrincipal>()?.name