package com.kerosene.testunisafe.data.dto.shopping

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GetShoppingListDto(
    @SerialName("item_list") val itemList: List<ShoppingItemDto>? = null,
    @SerialName("success") val success: Boolean? = null
)
