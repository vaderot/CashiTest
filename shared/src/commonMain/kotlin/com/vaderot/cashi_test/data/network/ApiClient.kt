package com.vaderot.cashi_test.data.network

import io.ktor.client.*
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.http.ContentType
import io.ktor.http.URLProtocol
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

expect class PlatformHttpClient() {
    fun getHttpClientEngine(): HttpClientEngine
}

private const val BASE_API_URL = "192.168.31.48:8080"
class ApiClient {

    private val httpClient = createHttpClient(PlatformHttpClient().getHttpClientEngine())
    
    fun getClient(): HttpClient = httpClient
    
    companion object {
        private var instance: ApiClient? = null
        
        fun getInstance(): ApiClient {
            if (instance == null) {
                instance = ApiClient()
            }
            return instance!!
        }
    }
}

fun createHttpClient(engine: HttpClientEngine): HttpClient {
    return HttpClient(engine) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
        install(Logging) {
//            logger = Logger.DEFAULT
            level = LogLevel.ALL
        }
        install(HttpTimeout){
            requestTimeoutMillis = 3000
        }
        install(DefaultRequest){
            url {
                host = BASE_API_URL
                protocol = URLProtocol.HTTP //todo remove, used just for test server
//                protocol = URLProtocol.HTTPS
//                headers{
//                    append(HttpHeaders.Authorization, "some header")
//                }
                contentType(ContentType.Application.Json)
            }
        }
    }
} 