package com.example.supplynestinventory.model

import androidx.compose.ui.graphics.Color
import com.example.supplynestinventory.ui.theme.Brown
import com.example.supplynestinventory.ui.theme.Orange
import com.example.supplynestinventory.ui.theme.Teal

data class InventoryCategory(
    val name: String,
    val count: Int,
    val iconColor: Color,
    val iconType: CategoryIcon
)

enum class CategoryIcon {
    YARN,
    HOOK,
    NEEDLE,
    STITCH_MARKER
}

// Sample data matching the design
val sampleCategories = listOf(
    InventoryCategory("Yarn", 6, Teal, CategoryIcon.YARN),
    InventoryCategory("Hooks", 4, Brown, CategoryIcon.HOOK),
    InventoryCategory("Needles", 12, Brown, CategoryIcon.NEEDLE),
    InventoryCategory("Stitch Markers", 9, Orange, CategoryIcon.STITCH_MARKER)
)

