package com.vaderot.cashi_test.data.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin

actual class PlatformHttpClient {
    actual fun getHttpClientEngine(): HttpClientEngine {
        return Darwin.create()
    }
}