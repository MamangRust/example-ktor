package com.sanedge.handler

import com.sanedge.domain.requests.saldo.CreateSaldoRequest
import com.sanedge.domain.requests.saldo.UpdateSaldoRequest
import com.sanedge.service.ISaldoService
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.saldoRoutes(saldoService: ISaldoService) {
    route("/saldos") {
        authenticate {
            get {
                call.respond(saldoService.getSaldos())
            }
            get("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@get call.respond("Invalid ID")
                call.respond(saldoService.getSaldo(id))
            }
            get("/user/{userId}") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                    ?: return@get call.respond("Invalid userId")
                call.respond(saldoService.getSaldosByUserId(userId))
            }
            get("/user/{userId}/single") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                    ?: return@get call.respond("Invalid userId")
                call.respond(saldoService.getSaldoByUserId(userId))
            }
            post {
                val input = call.receive<CreateSaldoRequest>()
                call.respond(saldoService.createSaldo(input))
            }
            put {
                val input = call.receive<UpdateSaldoRequest>()
                call.respond(saldoService.updateSaldo(input))
            }
            delete("/{id}") {
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: return@delete call.respond("Invalid ID")
                call.respond(saldoService.deleteSaldo(id))
            }
        }
    }
}
