package com.sanedge

import com.sanedge.config.DatabaseManager
import io.ktor.server.application.*
import io.ktor.server.netty.*
import org.koin.ktor.ext.inject

fun main(args: Array<String>) {
    EngineMain.main(args)
}

fun Application.module() {
    configureCORS()
    configureMonitoring()
    configureKoin()

    val databaseManager: DatabaseManager by inject()
    databaseManager.createTables()

    configureSerialization()
    configureSecurity()
    configureRouting()
}
