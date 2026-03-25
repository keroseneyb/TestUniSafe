package com.kerosene.testunisafe.data.di

import com.kerosene.testunisafe.data.local.SessionManager
import com.kerosene.testunisafe.data.remote.AuthService
import com.kerosene.testunisafe.data.remote.ShoppingService
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val networkModule = module {
    single {
        val sessionManager: SessionManager = get()
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                    isLenient = true
                })
            }

            install(Logging) {
                logger = Logger.SIMPLE
                level = LogLevel.ALL
            }

            install(Auth) {
                bearer {
                    loadTokens {
                        val key = sessionManager.authKey.first()
                        if (key != null) BearerTokens(key, "") else null
                    }
                }
            }

            HttpResponseValidator {
                validateResponse { response ->
                    if (response.status == HttpStatusCode.Unauthorized) {
                        sessionManager.clearSession()
                    }
                }
            }

            defaultRequest {
                url("https://cyber-unisafe.ru/shopping/v4/")
            }
        }
    }
    single { AuthService(get()) }
    single { ShoppingService(get()) }
}
