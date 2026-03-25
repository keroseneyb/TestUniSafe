package com.kerosene.testunisafe.domain.entity.shopping

import kotlinx.serialization.Serializable

@Serializable
data class ShoppingList(
    val id: Int,
    val name: String,
    val items: List<ShoppingItem> = emptyList()
)
