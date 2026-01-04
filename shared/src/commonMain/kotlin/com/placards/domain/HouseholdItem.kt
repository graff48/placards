package com.placards.domain

data class HouseholdItem(
    val id: String,
    val title: String,
    val description: String,
    val price: Double,
    val condition: ItemCondition,
    val category: ItemCategory,
    val imageUrl: String?,
    val imageResName: String?,
    val seller: Seller
)

data class Seller(
    val id: String,
    val name: String,
    val location: String,
    val rating: Float
)

enum class ItemCondition(val displayName: String) {
    NEW("New"),
    LIKE_NEW("Like New"),
    GOOD("Good"),
    FAIR("Fair"),
    POOR("Poor")
}

enum class ItemCategory(val displayName: String) {
    FURNITURE("Furniture"),
    ELECTRONICS("Electronics"),
    KITCHEN("Kitchen"),
    DECOR("Decor"),
    APPLIANCES("Appliances"),
    OUTDOOR("Outdoor"),
    OTHER("Other")
}
