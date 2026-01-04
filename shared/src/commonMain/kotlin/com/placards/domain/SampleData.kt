package com.placards.domain

/**
 * Sample data for demonstration purposes
 */
object SampleData {

    val sampleSeller = Seller(
        id = "seller_001",
        name = "John's Garage Sale",
        location = "Portland, OR",
        rating = 4.8f
    )

    val sampleItem = HouseholdItem(
        id = "item_001",
        title = "Vintage Mid-Century Coffee Table",
        description = "Beautiful solid oak coffee table from the 1960s. Minor wear on the legs but otherwise in excellent condition. Perfect for a living room or den.",
        price = 125.00,
        condition = ItemCondition.GOOD,
        category = ItemCategory.FURNITURE,
        imageUrl = null,
        imageResName = "img_coffee_table",
        seller = sampleSeller
    )

    val sampleItems = listOf(
        sampleItem,
        HouseholdItem(
            id = "item_002",
            title = "KitchenAid Stand Mixer",
            description = "5-quart professional mixer in red. Works perfectly, includes all original attachments.",
            price = 180.00,
            condition = ItemCondition.LIKE_NEW,
            category = ItemCategory.KITCHEN,
            imageUrl = null,
            imageResName = "img_stand_mixer",
            seller = Seller(
                id = "seller_002",
                name = "Mary's Kitchen",
                location = "Seattle, WA",
                rating = 4.9f
            )
        ),
        HouseholdItem(
            id = "item_003",
            title = "Samsung 55\" Smart TV",
            description = "2021 model, crystal clear picture. Selling because we upgraded to a larger size.",
            price = 350.00,
            condition = ItemCondition.LIKE_NEW,
            category = ItemCategory.ELECTRONICS,
            imageUrl = null,
            imageResName = "img_smart_tv",
            seller = Seller(
                id = "seller_003",
                name = "Tech Dave",
                location = "San Francisco, CA",
                rating = 4.5f
            )
        ),
        HouseholdItem(
            id = "item_004",
            title = "Vintage Record Player",
            description = "Classic turntable from the 1970s with built-in speakers. Fully functional with warm, authentic sound. Perfect for vinyl enthusiasts.",
            price = 125.00,
            condition = ItemCondition.GOOD,
            category = ItemCategory.ELECTRONICS,
            imageUrl = null,
            imageResName = "img_vintage_record_player",
            seller = Seller(
                id = "seller_004",
                name = "Vinyl Vintage",
                location = "Austin, TX",
                rating = 4.7f
            )
        )
    )
}
