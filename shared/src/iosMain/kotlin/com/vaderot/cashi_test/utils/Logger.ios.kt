package com.vaderot.cashi_test.utils

import platform.Foundation.NSLog

actual object Logger {
    actual fun d(tag: String, message: String) {
        NSLog("D/$tag: $message")
    }
    
    actual fun e(tag: String, message: String, throwable: Throwable?) {
        val errorInfo = throwable?.let { " - ${it.message}" } ?: ""
        NSLog("E/$tag: $message$errorInfo")
    }
    
    actual fun w(tag: String, message: String) {
        NSLog("W/$tag: $message")
    }
    
    actual fun i(tag: String, message: String) {
        NSLog("I/$tag: $message")
    }
} 