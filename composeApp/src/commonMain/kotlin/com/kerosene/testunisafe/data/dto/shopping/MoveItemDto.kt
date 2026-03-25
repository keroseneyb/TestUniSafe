package com.kerosene.testunisafe.data.dto.shopping

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MoveItemDto(
    @SerialName("success") val success: Boolean?
)
