package com.kerosene.testunisafe.domain.usecase

import com.kerosene.testunisafe.domain.entity.shopping.ShoppingItem
import com.kerosene.testunisafe.domain.repository.ShoppingRepository

class AddItemToListUseCase(
    private val shoppingRepository: ShoppingRepository
) {
    suspend operator fun invoke(listId: Int, name: String, count: Int): Result<ShoppingItem> = 
        shoppingRepository.addItemToList(listId, name, count)
}
