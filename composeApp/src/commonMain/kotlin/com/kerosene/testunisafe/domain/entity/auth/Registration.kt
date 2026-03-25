package com.kerosene.testunisafe.domain.entity.auth

import kotlinx.serialization.Serializable

@Serializable
data class Registration(
    val key: String,
    val success: Boolean,
)