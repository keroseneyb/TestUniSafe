package com.kerosene.testunisafe.domain.usecase

import com.kerosene.testunisafe.domain.entity.shopping.ShoppingList
import com.kerosene.testunisafe.domain.repository.ShoppingRepository

class GetAllShoppingListsUseCase(
    private val shoppingRepository: ShoppingRepository,
) {
    suspend operator fun invoke(): Result<List<ShoppingList>> =
        shoppingRepository.getAllShoppingLists()
}
