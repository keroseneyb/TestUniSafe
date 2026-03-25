package com.kerosene.testunisafe.domain.entity.shopping

import kotlinx.serialization.Serializable

@Serializable
data class ShoppingItem(
    val id: Int,
    val name: String,
    val count: Int,
    val isCrossed: Boolean
)
