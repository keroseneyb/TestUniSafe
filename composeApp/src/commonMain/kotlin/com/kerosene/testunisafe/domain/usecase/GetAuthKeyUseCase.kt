package com.kerosene.testunisafe.domain.usecase

import com.kerosene.testunisafe.domain.entity.auth.Auth
import com.kerosene.testunisafe.domain.repository.AuthRepository

class GetAuthKeyUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(appKey: String): Result<Auth> =
        authRepository.authenticateWithCode(appKey)
}