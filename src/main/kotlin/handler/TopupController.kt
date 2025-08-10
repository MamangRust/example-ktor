package com.sanedge.handler

import com.sanedge.domain.requests.topup.CreateTopupRequest
import com.sanedge.domain.requests.topup.UpdateTopupRequest
import com.sanedge.service.ITopupService
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route


fun Route.topupRoutes(topupService: ITopupService) {
    route("/topups") {
        authenticate {
            get {
                call.respond(topupService.getTopups())
            }
            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                call.respond(topupService.getTopup(id ?: return@get))
            }
            get("/user/{userId}") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                call.respond(topupService.getTopupUsers(userId ?: return@get))
            }
            get("/user/{userId}/single") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                call.respond(topupService.getTopupUser(userId ?: return@get))
            }
            post {
                val input = call.receive<CreateTopupRequest>()
                call.respond(topupService.createTopup(input))
            }
            put {
                val input = call.receive<UpdateTopupRequest>()
                call.respond(topupService.updateTopup(input))
            }
            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                call.respond(topupService.deleteTopup(id ?: return@delete))
            }
        }
    }
}