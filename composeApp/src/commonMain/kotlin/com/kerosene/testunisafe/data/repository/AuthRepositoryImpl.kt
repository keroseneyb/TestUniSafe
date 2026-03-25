package com.kerosene.testunisafe.data.repository

import com.kerosene.testunisafe.data.mappers.isSuccess
import com.kerosene.testunisafe.data.mappers.toAuthKey
import com.kerosene.testunisafe.data.mappers.toRegKey
import com.kerosene.testunisafe.data.remote.AuthService
import com.kerosene.testunisafe.domain.entity.auth.Auth
import com.kerosene.testunisafe.domain.entity.auth.Registration
import com.kerosene.testunisafe.domain.repository.AuthRepository
import com.kerosene.testunisafe.utils.Constants
import com.kerosene.testunisafe.utils.safeApiCall

class AuthRepositoryImpl(
    private val authService: AuthService,
) : AuthRepository {

    override suspend fun authenticateWithCode(appKey: String): Result<Auth> = safeApiCall {
        val response = authService.authenticateWithCode(appKey)
        check(response.isSuccess()) { response.error ?: Constants.KEY_ERROR }
        response.toAuthKey()
    }

    override suspend fun generateRegistrationCode(): Result<Registration> = safeApiCall {
        val response = authService.generateRegistrationCode()
        check(response.isSuccess()) { Constants.REGISTRATION_FAILED }
        response.toRegKey()
    }
}
