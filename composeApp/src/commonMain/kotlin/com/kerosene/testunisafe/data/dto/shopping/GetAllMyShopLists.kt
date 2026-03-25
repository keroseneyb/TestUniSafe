package com.kerosene.testunisafe.data.dto.shopping

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GetAllMyShopLists(
    @SerialName("shop_list") val shopLists: List<ShoppingListDto>? = null,
    @SerialName("success") val success: Boolean? = null
)
