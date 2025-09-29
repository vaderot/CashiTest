package com.vaderot.cashi_test.data.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp

actual class PlatformHttpClient {
    actual fun getHttpClientEngine(): HttpClientEngine {
        return OkHttp.create()
    }
}