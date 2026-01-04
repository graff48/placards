# Create New Placard

Create a new Placard for a household item with the name: **$ARGUMENTS**

## Instructions

Follow these steps to create a complete new Placard:

### Step 1: Parse the Item Name

Extract the item name from the arguments. Convert it to:
- **Title case** for display (e.g., "Wooden Bookshelf")
- **snake_case** for resource naming (e.g., "wooden_bookshelf")
- Generate a unique item ID (e.g., "item_004", "item_005", etc.)
- Generate a unique seller ID (e.g., "seller_004", "seller_005", etc.)

### Step 2: Create Vector Drawable Image

Create a new vector drawable at:
```
androidApp/src/main/res/drawable/img_<snake_case_name>.xml
```

The drawable should:
- Be 200dp x 150dp with viewport 200x150
- Visually represent the item type
- Use appropriate colors for the item category
- Include basic shapes that suggest the item

### Step 3: Add HouseholdItem to SampleData

Edit `shared/src/commonMain/kotlin/com/placards/domain/SampleData.kt`:

Add a new `HouseholdItem` to the `sampleItems` list with:
- Unique `id` (check existing items for next available number)
- `title` - The item name in title case
- `description` - A realistic 1-2 sentence description of a pre-owned item
- `price` - A reasonable price for a used household item
- `condition` - Choose appropriate: NEW, LIKE_NEW, GOOD, FAIR, or POOR
- `category` - Choose appropriate: FURNITURE, ELECTRONICS, KITCHEN, DECOR, APPLIANCES, OUTDOOR, or OTHER
- `imageUrl` - Set to `null`
- `imageResName` - Set to `"img_<snake_case_name>"`
- `seller` - Create a new Seller with realistic name, US city location, and rating between 4.0-5.0

### Step 4: Add to Display List

Edit `androidApp/src/main/kotlin/com/placards/android/MainActivity.kt`:

Add the new item's ID to the `itemIds` list in `PlacardScreen()`.

### Step 5: Verify

List all the files that were created/modified and summarize the new Placard details:
- Item title and price
- Category and condition
- Seller name and location
- Image resource name

## Example

If the argument is "leather armchair", create:
- File: `img_leather_armchair.xml`
- Title: "Leather Armchair"
- Resource name: "img_leather_armchair"
- A furniture item with appropriate price ($150-400 range)
