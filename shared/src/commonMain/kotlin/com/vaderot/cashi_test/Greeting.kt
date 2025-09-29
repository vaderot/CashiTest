package com.vaderot.cashi_test

class Greeting {
    private val platform: Platform = getPlatform()

    fun greet(): String {
        return "Hello!!, ${platform.name}!"
    }
}