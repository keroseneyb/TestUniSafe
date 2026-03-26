package com.kerosene.testunisafe.data.dto.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthDto(
    @SerialName("key") val key: String? = null,
    @SerialName("success") val success: Boolean?,
    @SerialName("error") val error: String? = null,
)