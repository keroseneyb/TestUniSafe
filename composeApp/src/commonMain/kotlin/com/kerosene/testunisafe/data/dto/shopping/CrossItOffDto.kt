package com.kerosene.testunisafe.data.dto.shopping

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CrossItOffDto(
    @SerialName("success") val success: Boolean?
)
