package com.kerosene.testunisafe.data.remote

import com.kerosene.testunisafe.data.dto.shopping.AddToShoppingListDto
import com.kerosene.testunisafe.data.dto.shopping.CreateShoppingListDto
import com.kerosene.testunisafe.data.dto.shopping.CrossItOffDto
import com.kerosene.testunisafe.data.dto.shopping.GetAllMyShopLists
import com.kerosene.testunisafe.data.dto.shopping.GetShoppingListDto
import com.kerosene.testunisafe.data.dto.shopping.MoveItemDto
import com.kerosene.testunisafe.data.dto.shopping.RemoveFromListDto
import com.kerosene.testunisafe.data.dto.shopping.RemoveShoppingDto
import com.kerosene.testunisafe.data.dto.shopping.UpdateShoppingListDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.url

class ShoppingService(private val httpClient: HttpClient) {

    suspend fun createShoppingList(appKey: String, name: String): CreateShoppingListDto {
        return httpClient.post {
            url("CreateShoppingList")
            parameter("key", appKey)
            parameter("name", name)
        }.body()
    }

    suspend fun removeShoppingList(id: Int): RemoveShoppingDto {
        return httpClient.post {
            url("RemoveShoppingList")
            parameter("list_id", id)
        }.body()
    }

    suspend fun getAllMyShopLists(appKey: String): GetAllMyShopLists {
        return httpClient.get {
            url("GetAllMyShopLists")
            parameter("key", appKey)
        }.body()
    }

    suspend fun getShoppingList(id: Int): GetShoppingListDto {
        return httpClient.get {
            url("GetShoppingList")
            parameter("list_id", id)
        }.body()
    }

    suspend fun moveItem(listId: Int, toId: Int): MoveItemDto {
        return httpClient.post {
            url("MoveItem")
            parameter("listId", listId)
            parameter("toId", toId)
        }.body()
    }

    suspend fun crossItOff(id: Int): CrossItOffDto {
        return httpClient.post {
            url("CrossItOff")
            parameter("id", id)
        }.body()
    }

    suspend fun updateShoppingList(id: Int, name: String, n: Int): UpdateShoppingListDto {
        return httpClient.post {
            url("UpdateShoppingList")
            parameter("id", id)
            parameter("value", name)
            parameter("n", n)
        }.body()
    }

    suspend fun addToShoppingList(id: Int, name: String, n: Int): AddToShoppingListDto {
        return httpClient.post {
            url("AddToShoppingList")
            parameter("id", id)
            parameter("value", name)
            parameter("n", n)
        }.body()
    }

    suspend fun removeFromList(id: Int): RemoveFromListDto {
        return httpClient.post {
            url("RemoveFromList")
            parameter("item_id", id)
        }.body()
    }
}