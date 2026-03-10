package org.example.project.data

import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

private const val MOBILE_API_KEY = "qzjvTdEGGzT8nZGRZVd4e47a3UwuuVJR"

val httpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }

    install(Logging) {
        level = LogLevel.ALL
    }

    defaultRequest {
        header("X-API-Key", MOBILE_API_KEY)
    }
}