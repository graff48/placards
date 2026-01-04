# Adding a New Placard

This guide explains how to add a new household item placard to the Placards app.

## Overview

A Placard displays a pre-owned household item for sale. Each placard requires:
1. An image (vector drawable)
2. A `HouseholdItem` data entry
3. Registration in the display list

## Steps

### 1. Create the Image Drawable

Create a vector drawable XML file in:
```
androidApp/src/main/res/drawable/img_<item_name>.xml
```

Example template:
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="200dp"
    android:height="150dp"
    android:viewportWidth="200"
    android:viewportHeight="150">

    <!-- Add your vector paths here -->
    <path
        android:fillColor="#RRGGBB"
        android:pathData="..." />
</vector>
```

**Naming convention:** Use `img_` prefix followed by snake_case item name (e.g., `img_dining_chair.xml`).

### 2. Add the HouseholdItem Entry

Edit `shared/src/commonMain/kotlin/com/placards/domain/SampleData.kt` and add a new item to the `sampleItems` list:

```kotlin
HouseholdItem(
    id = "item_004",  // Unique ID
    title = "Your Item Title",
    description = "Detailed description of the item condition and features.",
    price = 99.00,
    condition = ItemCondition.GOOD,  // NEW, LIKE_NEW, GOOD, FAIR, POOR
    category = ItemCategory.FURNITURE,  // See categories below
    imageUrl = null,
    imageResName = "img_your_item",  // Must match drawable filename (without .xml)
    seller = Seller(
        id = "seller_004",
        name = "Seller Name",
        location = "City, ST",
        rating = 4.5f
    )
)
```

**Available categories:**
- `FURNITURE`
- `ELECTRONICS`
- `KITCHEN`
- `DECOR`
- `APPLIANCES`
- `OUTDOOR`
- `OTHER`

**Available conditions:**
- `NEW` - Never used
- `LIKE_NEW` - Minimal wear
- `GOOD` - Normal wear, fully functional
- `FAIR` - Visible wear, functional
- `POOR` - Significant wear or minor issues

### 3. Display the Placard

Edit `androidApp/src/main/kotlin/com/placards/android/MainActivity.kt` and add the item ID to the `itemIds` list:

```kotlin
val itemIds = remember {
    listOf(
        SampleData.sampleItems[0].id,
        SampleData.sampleItems[1].id,
        SampleData.sampleItems[2].id,
        SampleData.sampleItems[3].id   // Your new item
    )
}
```

Alternatively, display all items dynamically:
```kotlin
val itemIds = remember {
    SampleData.sampleItems.map { it.id }
}
```

## Architecture Notes

The app follows the **MVI (Model-View-Intent)** pattern:

```
┌─────────────┐     Intent      ┌─────────────────┐
│   Placard   │ ──────────────► │ PlacardViewModel │
│    (View)   │                 │                  │
│             │ ◄────────────── │    Reducer       │
└─────────────┘     State       └─────────────────┘
```

- **State**: `Loading`, `Content`, or `Error`
- **Intent**: User actions (`ToggleFavorite`, `ContactSeller`, `ShareItem`)
- **Effect**: One-shot events (toasts, navigation)

Each `PlacardItem` composable gets its own `PlacardViewModel` instance, keyed by item ID. This ensures independent state management per placard.

## File Reference

| File | Purpose |
|------|---------|
| `shared/.../domain/HouseholdItem.kt` | Data models |
| `shared/.../domain/SampleData.kt` | Sample item data |
| `shared/.../mvi/PlacardContract.kt` | State, Intent, Effect definitions |
| `shared/.../mvi/PlacardReducer.kt` | State transition logic |
| `androidApp/.../viewmodel/PlacardViewModel.kt` | Android ViewModel |
| `androidApp/.../ui/placard/Placard.kt` | UI composable |
| `androidApp/.../MainActivity.kt` | Screen composition |
| `androidApp/.../res/drawable/img_*.xml` | Item images |

## Testing Your Changes

Build and run:
```bash
./gradlew :androidApp:installDebug
```

Verify:
- [ ] Image displays correctly in the placard
- [ ] Title, price, and description are accurate
- [ ] Condition badge shows correct color
- [ ] Seller info appears at bottom
- [ ] Favorite toggle works independently
- [ ] Share and Contact buttons trigger toasts
