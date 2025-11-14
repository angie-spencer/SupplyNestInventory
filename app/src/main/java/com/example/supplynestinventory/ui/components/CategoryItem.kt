package com.example.supplynestinventory.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.supplynestinventory.model.CategoryIcon
import com.example.supplynestinventory.model.InventoryCategory
import com.example.supplynestinventory.ui.theme.DarkGrey
import com.example.supplynestinventory.ui.theme.LightGrey

@Composable
fun CategoryItem(
    category: InventoryCategory,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(LightGrey, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Icon
        CategoryIcon(iconType = category.iconType, color = category.iconColor)
        
        // Category name
        Text(
            text = category.name,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = DarkGrey,
            modifier = Modifier.weight(1f).padding(start = 16.dp)
        )
        
        // Count
        Text(
            text = category.count.toString(),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGrey
        )
    }
}

@Composable
fun CategoryIcon(iconType: CategoryIcon, color: Color) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        // Simple icon representation - in a real app, you'd use vector drawables
        // For now, we'll use a colored circle as a placeholder
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.3f))
        )
    }
}

