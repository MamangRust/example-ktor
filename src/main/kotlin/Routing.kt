package com.sanedge

import com.sanedge.config.LOGGER
import com.sanedge.handler.authRoutes
import com.sanedge.handler.saldoRoutes
import com.sanedge.handler.topupRoutes
import com.sanedge.handler.transferRoutes
import com.sanedge.handler.withdrawRoutes
import com.sanedge.service.AuthService
import com.sanedge.service.IAuthService
import com.sanedge.service.ISaldoService
import com.sanedge.service.ITopupService
import com.sanedge.service.ITransferService
import com.sanedge.service.IWithdrawService
import com.sanedge.service.SaldoService
import com.sanedge.service.TopupService
import com.sanedge.service.TransferService
import com.sanedge.service.WithdrawService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import org.koin.ktor.ext.inject

fun Application.configureRouting() {
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            LOGGER.error("Exception: {}, ", cause.message, cause)
            call.respondText(text = "500: $cause", status = HttpStatusCode.InternalServerError)
        }
    }

    val authService by inject<IAuthService>()
    val saldoService by inject<ISaldoService>()
    val topupService by inject<ITopupService>()
    val transferService by inject<ITransferService>()
    val withdrawService by inject<IWithdrawService>()

    routing {
        get("/") { call.respondText("Hello World!") }
        route("/api"){
            authRoutes(authService)
            saldoRoutes(saldoService)
            topupRoutes(topupService)
            transferRoutes(transferService)
            withdrawRoutes(withdrawService)
        }
    }
}
