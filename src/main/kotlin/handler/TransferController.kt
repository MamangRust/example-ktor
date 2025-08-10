package com.sanedge.handler

import com.sanedge.domain.requests.transfer.CreateTransferRequest
import com.sanedge.domain.requests.transfer.UpdateTransferRequest
import com.sanedge.service.ITransferService
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route


fun Route.transferRoutes(transferService: ITransferService) {
    route("/transfers") {
        authenticate {
            get {
                call.respond(transferService.getTransfers())
            }
            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                call.respond(transferService.getTransfer(id ?: return@get))
            }
            get("/user/{userId}") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                call.respond(transferService.getTransferUsers(userId ?: return@get))
            }
            get("/user/{userId}/single") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                call.respond(transferService.getTransferUser(userId ?: return@get))
            }
            post {
                val input = call.receive<CreateTransferRequest>()
                call.respond(transferService.createTransfer(input))
            }
            put {
                val input = call.receive<UpdateTransferRequest>()
                call.respond(transferService.updateTransfer(input))
            }
            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                call.respond(transferService.deleteTransfer(id ?: return@delete))
            }
        }
    }
}