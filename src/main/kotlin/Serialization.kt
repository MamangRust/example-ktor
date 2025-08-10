package com.sanedge


import com.fasterxml.jackson.databind.SerializationFeature
import io.ktor.serialization.jackson.jackson
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        jackson {
            registerModule(JavaTimeModule())
            disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            enable(SerializationFeature.INDENT_OUTPUT)
        }
    }
}