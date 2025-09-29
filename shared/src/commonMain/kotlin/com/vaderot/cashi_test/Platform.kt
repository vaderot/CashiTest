package com.vaderot.cashi_test

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform