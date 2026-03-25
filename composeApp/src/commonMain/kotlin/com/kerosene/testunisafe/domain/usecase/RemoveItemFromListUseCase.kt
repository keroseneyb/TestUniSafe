package com.kerosene.testunisafe.domain.usecase

import com.kerosene.testunisafe.domain.repository.ShoppingRepository

class RemoveItemFromListUseCase(
    private val shoppingRepository: ShoppingRepository
) {
    suspend operator fun invoke(listId: Int, itemId: Int): Result<Boolean> = 
        shoppingRepository.removeItemFromList(listId, itemId)
}
