package com.kerosene.testunisafe.data.remote

import com.kerosene.testunisafe.data.dto.auth.AuthDto
import com.kerosene.testunisafe.data.dto.auth.RegistrationDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.url

class AuthService(private val httpClient: HttpClient) {

    suspend fun authenticateWithCode(appKey: String): AuthDto {
        return httpClient.get {
            url("Authentication")
            parameter("key", appKey)
        }.body()
    }

    suspend fun generateRegistrationCode(): RegistrationDto {
        return httpClient.post {
            url("Registration")
        }.body()
    }
}