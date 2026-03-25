package com.kerosene.testunisafe.data.dto.shopping

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShoppingListDto(
    @SerialName("id") val id: String? = null,
    @SerialName("name") val name: String? = null
)
