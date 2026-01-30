package com.example.bt_a2000m.sync

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

object SupabaseHttp {
    val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                    isLenient = true
                }
            )
        }

        install(DefaultRequest) {
            // ✅ Không dùng header() để khỏi lỗi unresolved -> dùng headers.append()
            headers.append("apikey", SupabaseConfig.API_KEY)
            headers.append(HttpHeaders.Authorization, "Bearer ${SupabaseConfig.API_KEY}")
            headers.append(HttpHeaders.Accept, "application/json")
            headers.append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
        }
    }
}
