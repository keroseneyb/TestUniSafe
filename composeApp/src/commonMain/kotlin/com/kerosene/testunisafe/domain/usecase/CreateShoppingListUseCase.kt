package com.kerosene.testunisafe.domain.usecase

import com.kerosene.testunisafe.domain.repository.ShoppingRepository

class CreateShoppingListUseCase(
    private val shoppingRepository: ShoppingRepository,
) {
    suspend operator fun invoke(name: String): Result<Int> =
        shoppingRepository.createShoppingList(name)
}
