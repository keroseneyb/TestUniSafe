package com.kerosene.testunisafe.domain.usecase

import com.kerosene.testunisafe.domain.repository.ShoppingRepository

class CrossItOffUseCase(
    private val repository: ShoppingRepository,
) {
    suspend operator fun invoke(id: Int): Result<Boolean> = repository.crossItOff(id)
}
