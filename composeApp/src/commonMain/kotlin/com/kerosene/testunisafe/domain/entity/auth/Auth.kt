package com.kerosene.testunisafe.domain.entity.auth

import kotlinx.serialization.Serializable

@Serializable
data class Auth(
    val key: String,
)