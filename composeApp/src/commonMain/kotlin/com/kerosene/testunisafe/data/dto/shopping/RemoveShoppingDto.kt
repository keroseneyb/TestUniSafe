package com.kerosene.testunisafe.data.dto.shopping

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoveShoppingDto(@SerialName("success") val success: Boolean?)