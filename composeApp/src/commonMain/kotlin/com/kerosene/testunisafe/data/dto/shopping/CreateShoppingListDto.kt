package com.kerosene.testunisafe.data.dto.shopping

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateShoppingListDto(
    @SerialName("list_id") val id: String? = null,
    @SerialName("success") val success: Boolean? = null
)