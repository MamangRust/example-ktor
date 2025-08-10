package com.sanedge.handler

import com.sanedge.domain.requests.withdraw.CreateWithdrawRequest
import com.sanedge.domain.requests.withdraw.UpdateWithdrawRequest
import com.sanedge.service.IWithdrawService
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route


fun Route.withdrawRoutes(withdrawService: IWithdrawService) {
    route("/withdraws") {
        authenticate{
            get {
                call.respond(withdrawService.getWithdraws())
            }
            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                call.respond(withdrawService.getWithdraw(id ?: return@get))
            }
            get("/user/{userId}") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                call.respond(withdrawService.getWithdrawsByUser(userId ?: return@get))
            }
            get("/user/{userId}/single") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                call.respond(withdrawService.getWithdrawByUser(userId ?: return@get))
            }
            post {
                val input = call.receive<CreateWithdrawRequest>()
                call.respond(withdrawService.createWithdraw(input))
            }
            put {
                val input = call.receive<UpdateWithdrawRequest>()
                call.respond(withdrawService.updateWithdraw(input))
            }
            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                call.respond(withdrawService.deleteWithdraw(id ?: return@delete))
            }
        }
    }
}
