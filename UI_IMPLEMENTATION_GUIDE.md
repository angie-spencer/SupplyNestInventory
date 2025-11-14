# Step-by-Step Guide: Creating SupplyNest Inventory UI

This guide walks you through creating the SupplyNest inventory management app UI in Android Studio using Jetpack Compose.

## Overview
The app features:
- Header with logo and app name
- Search bar
- List of inventory categories with icons and counts
- Bottom navigation bar with 4 tabs

## Step 1: Add Navigation Dependency

1. Open `gradle/libs.versions.toml`
2. Add navigation version to `[versions]` section:
   ```
   navigationCompose = "2.8.4"
   ```
3. Add navigation library to `[libraries]` section:
   ```
   androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
   ```
4. Open `app/build.gradle.kts`
5. Add to dependencies:
   ```
   implementation(libs.androidx.navigation.compose)
   ```
6. Sync Gradle files (File → Sync Project with Gradle Files)

## Step 2: Update Theme Colors

1. Open `app/src/main/java/com/example/supplynestinventory/ui/theme/Color.kt`
2. Replace the default colors with SupplyNest colors:
   - Teal (#4ECDC4) for yarn
   - Brown (#8B6F47) for nest/hooks/needles
   - Beige (#F5F5DC) for background
   - Light Grey (#E0E0E0) for cards
   - Dark Grey (#424242) for text
   - Orange (#FF8C42) for stitch markers
   - Green (#4CAF50) for home icon

3. Open `app/src/main/java/com/example/supplynestinventory/ui/theme/Theme.kt`
4. Update `LightColorScheme` to use the new colors

## Step 3: Create Data Model

1. Create new file: `app/src/main/java/com/example/supplynestinventory/model/InventoryCategory.kt`
2. Define:
   - `InventoryCategory` data class with name, count, iconColor, and iconType
   - `CategoryIcon` enum for icon types
   - `sampleCategories` list with sample data (Yarn: 6, Hooks: 4, Needles: 12, Stitch Markers: 9)

## Step 4: Create Header Component

1. Create new file: `app/src/main/java/com/example/supplynestinventory/ui/components/Header.kt`
2. Create `SupplyNestHeader` composable:
   - Row layout with horizontal padding
   - Logo: Brown circle (nest) with teal circle (yarn ball) inside
   - App name "SupplyNest" in bold, dark grey text

## Step 5: Create Search Bar Component

1. Create new file: `app/src/main/java/com/example/supplynestinventory/ui/components/SearchBar.kt`
2. Create `SearchBar` composable:
   - Light grey rounded rectangle background
   - Search icon on the left
   - "Search" placeholder text
   - Height: 48dp, rounded corners: 12dp

## Step 6: Create Category List Item Component

1. Create new file: `app/src/main/java/com/example/supplynestinventory/ui/components/CategoryItem.kt`
2. Create `CategoryItem` composable:
   - Light grey card with rounded corners
   - Icon on the left (colored circle based on category)
   - Category name in the middle
   - Count on the right
   - Height: 72dp

3. Create `CategoryIcon` composable:
   - Colored circle representing the category icon
   - Size: 48dp

## Step 7: Create Bottom Navigation Component

1. Create new file: `app/src/main/java/com/example/supplynestinventory/ui/components/BottomNavigation.kt`
2. Create `BottomNavItem` sealed class with:
   - Home (green icon when selected)
   - Inventory
   - Add
   - Settings

3. Create `SupplyNestBottomNavigation` composable:
   - Uses Material3 `NavigationBar`
   - 4 items with icons and labels
   - Highlights selected item

## Step 8: Create Home Screen

1. Create new file: `app/src/main/java/com/example/supplynestinventory/ui/screens/HomeScreen.kt`
2. Create `HomeScreen` composable:
   - Uses `Scaffold` for layout
   - Header in `topBar`
   - Bottom navigation in `bottomBar`
   - `LazyColumn` for scrollable content:
     - Search bar at top
     - List of category items
     - Spacing: 12dp between items

## Step 9: Update MainActivity

1. Open `app/src/main/java/com/example/supplynestinventory/MainActivity.kt`
2. Replace `Greeting` composable with `HomeScreen`
3. Wrap in `Surface` with background color
4. Update preview to show `HomeScreen`

## Step 10: Test the App

1. Build the project (Build → Make Project)
2. Run on an emulator or device (Run → Run 'app')
3. Verify:
   - Header displays correctly
   - Search bar appears
   - All 4 categories show with correct counts
   - Bottom navigation works
   - Colors match the design

## File Structure Created

```
app/src/main/java/com/example/supplynestinventory/
├── MainActivity.kt (updated)
├── model/
│   └── InventoryCategory.kt (new)
├── ui/
│   ├── components/
│   │   ├── Header.kt (new)
│   │   ├── SearchBar.kt (new)
│   │   ├── CategoryItem.kt (new)
│   │   └── BottomNavigation.kt (new)
│   ├── screens/
│   │   └── HomeScreen.kt (new)
│   └── theme/
│       ├── Color.kt (updated)
│       └── Theme.kt (updated)
```

## Next Steps (Optional Enhancements)

1. **Add Vector Drawables**: Replace placeholder icons with proper vector drawables for yarn, hooks, needles, and stitch markers
2. **Implement Search Functionality**: Make the search bar functional
3. **Add Navigation**: Implement navigation between screens when bottom nav items are clicked
4. **Add Database**: Store inventory data in Room database
5. **Add Item Details**: Create detail screens for each category
6. **Add Item Management**: Implement add/edit/delete functionality

## Notes

- Icons are currently represented as colored circles. In production, use proper vector drawables
- The Inventory icon in bottom nav uses Settings icon as placeholder - replace with grid icon
- Sample data is hardcoded - replace with database queries in production
- Colors can be adjusted in `Color.kt` to match your exact design specifications

