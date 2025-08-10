package com.sanedge.handler

import com.sanedge.domain.requests.auth.LoginRequest
import com.sanedge.domain.requests.auth.RegisterRequest
import com.sanedge.service.IAuthService
import com.sanedge.userId
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route


fun Route.authRoutes(authService: IAuthService) {
    route("/auth") {
        post("/register") {
            val request = call.receive<RegisterRequest>()
            val result = authService.registerUser(request)
            call.respond(HttpStatusCode.OK, result)
        }

        post("/login") {
            val request = call.receive<LoginRequest>()
            val result = authService.loginUser(request)
            call.respond(HttpStatusCode.OK, result)
        }

        authenticate {
            get ("/me") {
                val userId = call.userId().toInt()
                val result = authService.getMe(userId)
                call.respond(HttpStatusCode.OK, result)
            }
        }
    }
}
