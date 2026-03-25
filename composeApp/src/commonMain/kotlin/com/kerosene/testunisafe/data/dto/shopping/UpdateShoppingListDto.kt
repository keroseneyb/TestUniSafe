package com.kerosene.testunisafe.data.dto.shopping

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpdateShoppingListDto(
    @SerialName("id") val itemId: String? = null,
    @SerialName("value") val name: String? = null,
    @SerialName("n") val number: String? = null
)
