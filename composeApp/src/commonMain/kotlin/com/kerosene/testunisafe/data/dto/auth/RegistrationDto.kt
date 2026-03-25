package com.kerosene.testunisafe.data.dto.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegistrationDto(
    @SerialName("key") val key: String?,
    @SerialName("success") val success: Boolean?,
)