package com.kerosene.testunisafe.data.mappers

import com.kerosene.testunisafe.data.dto.shopping.AddToShoppingListDto
import com.kerosene.testunisafe.data.dto.shopping.CreateShoppingListDto
import com.kerosene.testunisafe.data.dto.shopping.CrossItOffDto
import com.kerosene.testunisafe.data.dto.shopping.GetAllMyShopLists
import com.kerosene.testunisafe.data.dto.shopping.GetShoppingListDto
import com.kerosene.testunisafe.data.dto.shopping.MoveItemDto
import com.kerosene.testunisafe.data.dto.shopping.RemoveShoppingDto
import com.kerosene.testunisafe.data.dto.shopping.ShoppingItemDto
import com.kerosene.testunisafe.data.dto.shopping.ShoppingListDto
import com.kerosene.testunisafe.domain.entity.shopping.ShoppingItem
import com.kerosene.testunisafe.domain.entity.shopping.ShoppingList

fun ShoppingItemDto.toDomain(): ShoppingItem = ShoppingItem(
    id = id?.toIntOrNull() ?: 0,
    name = name ?: "",
    count = count?.toIntOrNull() ?: 0,
    isCrossed = isCrossed ?: false
)

fun ShoppingListDto.toDomain(itemsResponse: GetShoppingListDto): ShoppingList = ShoppingList(
    id = id?.toIntOrNull() ?: 0,
    name = name ?: "",
    items = if (itemsResponse.success == true) {
        itemsResponse.itemList?.map { it.toDomain() } ?: emptyList()
    } else {
        emptyList()
    }
)

fun AddToShoppingListDto.toDomain(): ShoppingItem = ShoppingItem(
    id = itemId?.toIntOrNull() ?: 0,
    name = name ?: "",
    count = number?.toIntOrNull() ?: 0,
    isCrossed = false
)

fun GetAllMyShopLists.toDomain(): List<ShoppingListDto> = 
    if (success == true) shopLists ?: emptyList() else emptyList()

fun CreateShoppingListDto.toDomainId(): Int = id?.toIntOrNull() ?: 0
fun RemoveShoppingDto.toDomain(): Boolean = success == true
fun MoveItemDto.toDomain(): Boolean = success == true
fun CrossItOffDto.toDomain(): Boolean = success == true
