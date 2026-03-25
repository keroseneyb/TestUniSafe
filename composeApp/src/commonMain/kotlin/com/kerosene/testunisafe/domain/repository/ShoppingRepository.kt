package com.kerosene.testunisafe.domain.repository

import com.kerosene.testunisafe.domain.entity.shopping.ShoppingItem
import com.kerosene.testunisafe.domain.entity.shopping.ShoppingList

interface ShoppingRepository {
    suspend fun getAllShoppingLists(): Result<List<ShoppingList>>
    suspend fun createShoppingList(name: String): Result<Int>
    suspend fun removeShoppingList(listId: Int): Result<Boolean>
    suspend fun addItemToList(listId: Int, name: String, count: Int): Result<ShoppingItem>
    suspend fun removeItemFromList(listId: Int, itemId: Int): Result<Boolean>
    suspend fun updateItemInList(listId: Int, itemId: Int, name: String, count: Int): Result<Boolean>
    suspend fun moveItem(id: Int, toId: Int): Result<Boolean>
    suspend fun crossItOff(id: Int): Result<Boolean>
}