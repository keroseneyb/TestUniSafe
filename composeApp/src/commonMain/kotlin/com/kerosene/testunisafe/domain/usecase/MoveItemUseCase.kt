package com.kerosene.testunisafe.domain.usecase

import com.kerosene.testunisafe.domain.repository.ShoppingRepository

class MoveItemUseCase(
    private val repository: ShoppingRepository,
) {
    suspend operator fun invoke(id: Int, toId: Int): Result<Boolean> =
        repository.moveItem(id, toId)
}
