package com.kerosene.testunisafe.domain.repository

import com.kerosene.testunisafe.domain.entity.auth.Auth
import com.kerosene.testunisafe.domain.entity.auth.Registration

interface AuthRepository {
    suspend fun authenticateWithCode(appKey: String): Result<Auth>
    suspend fun generateRegistrationCode(): Result<Registration>
}