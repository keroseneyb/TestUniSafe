package com.kerosene.testunisafe.domain.usecase

import com.kerosene.testunisafe.domain.repository.ShoppingRepository

class UpdateItemInListUseCase(
    private val shoppingRepository: ShoppingRepository,
) {
    suspend operator fun invoke(
        listId: Int,
        itemId: Int,
        name: String,
        count: Int,
    ): Result<Boolean> =
        shoppingRepository.updateItemInList(listId, itemId, name, count)
}
