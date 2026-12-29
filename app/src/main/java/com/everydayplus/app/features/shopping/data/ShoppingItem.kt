package com.everydayplus.app.features.shopping.data

data class ShoppingItem(
    val id: String,
    val name: String,
    val quantity: Int = 1,
    val category: String = "General",
    val isChecked: Boolean = false,
    val priceEstimate: Double? = null
)
