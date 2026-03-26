package com.kerosene.testunisafe.domain.usecase

import com.kerosene.testunisafe.domain.repository.ShoppingRepository

class RemoveShoppingListUseCase(
    private val shoppingRepository: ShoppingRepository,
) {
    suspend operator fun invoke(listId: Int): Result<Boolean> =
        shoppingRepository.removeShoppingList(listId)
}
