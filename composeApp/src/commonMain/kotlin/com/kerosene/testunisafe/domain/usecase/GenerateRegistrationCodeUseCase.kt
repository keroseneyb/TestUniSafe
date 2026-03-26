package com.kerosene.testunisafe.domain.usecase

import com.kerosene.testunisafe.domain.entity.auth.Registration
import com.kerosene.testunisafe.domain.repository.AuthRepository

class GenerateRegistrationCodeUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(): Result<Registration> =
        authRepository.generateRegistrationCode()
}
