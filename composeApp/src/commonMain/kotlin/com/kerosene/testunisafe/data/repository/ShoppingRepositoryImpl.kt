package com.kerosene.testunisafe.data.repository

import com.kerosene.testunisafe.data.local.SessionManager
import com.kerosene.testunisafe.data.mappers.toDomain
import com.kerosene.testunisafe.data.mappers.toDomainId
import com.kerosene.testunisafe.data.remote.ShoppingService
import com.kerosene.testunisafe.domain.entity.shopping.ShoppingItem
import com.kerosene.testunisafe.domain.entity.shopping.ShoppingList
import com.kerosene.testunisafe.domain.repository.ShoppingRepository
import com.kerosene.testunisafe.utils.Constants
import com.kerosene.testunisafe.utils.safeApiCall
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first

class ShoppingRepositoryImpl(
    private val shoppingService: ShoppingService,
    private val sessionManager: SessionManager,
) : ShoppingRepository {

    private suspend fun getAppKey(): String {
        return sessionManager.authKey.first()?.takeIf { it.isNotBlank() }
            ?: sessionManager.registrationCode.first()?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException(Constants.AUTH_KEY_NOT_FOUND)
    }

    override suspend fun getAllShoppingLists(): Result<List<ShoppingList>> = safeApiCall {
        val appKey = getAppKey()
        val response = shoppingService.getAllMyShopLists(appKey)

        check(response.success == true) { Constants.FAILED_GET_LISTS }

        response.toDomain().map { listDto ->
            async {
                val itemsResponse = shoppingService.getShoppingList(listDto.id?.toIntOrNull() ?: 0)
                listDto.toDomain(itemsResponse)
            }
        }.awaitAll()
    }

    override suspend fun createShoppingList(name: String): Result<Int> = safeApiCall {
        val appKey = getAppKey()
        shoppingService.createShoppingList(appKey, name).run {
            check(success == true) { Constants.FAILED_CREATE_LIST }
            toDomainId()
        }
    }

    override suspend fun removeShoppingList(listId: Int): Result<Boolean> = safeApiCall {
        shoppingService.removeShoppingList(listId).toDomain()
    }

    override suspend fun addItemToList(
        listId: Int,
        name: String,
        count: Int,
    ): Result<ShoppingItem> =
        safeApiCall {
            shoppingService.addToShoppingList(listId, name, count).toDomain()
        }

    override suspend fun removeItemFromList(listId: Int, itemId: Int): Result<Boolean> =
        safeApiCall {
            shoppingService.removeFromList(itemId).itemId?.toIntOrNull() == itemId
        }

    override suspend fun updateItemInList(
        listId: Int,
        itemId: Int,
        name: String,
        count: Int,
    ): Result<Boolean> = safeApiCall {
        shoppingService.updateShoppingList(itemId, name, count).itemId?.toIntOrNull() == itemId
    }

    override suspend fun moveItem(id: Int, toId: Int): Result<Boolean> = safeApiCall {
        shoppingService.moveItem(id, toId).toDomain()
    }

    override suspend fun crossItOff(id: Int): Result<Boolean> = safeApiCall {
        shoppingService.crossItOff(id).toDomain()
    }
}