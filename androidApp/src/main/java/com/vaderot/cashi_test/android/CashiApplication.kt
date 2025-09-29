package com.vaderot.cashi_test.android

import android.app.Application
import com.google.firebase.FirebaseApp
import com.vaderot.cashi_test.android.di.androidModule
import com.vaderot.cashi_test.android.di.viewModelModule
import com.vaderot.cashi_test.di.baseModule
import com.vaderot.cashi_test.di.useCaseModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class CashiApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()

        FirebaseApp.initializeApp(this)

        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@CashiApplication)
            modules(
                baseModule,
                useCaseModule,
                androidModule,
                viewModelModule
            )
        }
    }
} 