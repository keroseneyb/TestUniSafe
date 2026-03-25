package com.kerosene.testunisafe.di

import com.kerosene.testunisafe.data.local.SessionManager
import com.kerosene.testunisafe.data.di.networkModule
import com.kerosene.testunisafe.feature.auth.di.authModule
import com.kerosene.testunisafe.feature.shopping.di.shoppingModule
import com.kerosene.testunisafe.main.MainViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

expect val platformModule: Module

val localModule = module {
    single { SessionManager(get()) }
}

val mainModule = module {
    viewModelOf(::MainViewModel)
}

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            platformModule,
            localModule,
            networkModule,
            authModule,
            shoppingModule,
            mainModule
        )
    }
}
