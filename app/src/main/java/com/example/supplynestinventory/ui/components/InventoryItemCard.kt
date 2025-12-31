package com.example.supplynestinventory.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.supplynestinventory.model.InventoryItem
import com.example.supplynestinventory.ui.theme.DarkGrey
import com.example.supplynestinventory.ui.theme.Teal
import java.text.SimpleDateFormat
import java.util.*

private val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

@Composable
fun InventoryItemCard(
    item: InventoryItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isYarn = item.category == "Yarn"
    val isHookOrNeedle = item.category == "Hooks" || item.category == "Needles"
    
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Main content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Name and Brand
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(
                        text = item.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGrey,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (item.brand.isNotBlank()) {
                        Text(
                            text = " • ${item.brand}",
                            fontSize = 14.sp,
                            color = DarkGrey.copy(alpha = 0.6f),
                            maxLines = 1
                        )
                    }
                }
                
                // Color information
                Column(
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    // Color name and tags
                    val colorDisplay = buildString {
                        val colorTags = item.colors.split(",").filter { it.isNotBlank() }
                        if (colorTags.isNotEmpty()) {
                            append(colorTags.joinToString(", "))
                        }
                        if (item.colorName.isNotBlank()) {
                            if (colorTags.isNotEmpty()) append(" • ")
                            append(item.colorName)
                        }
                    }
                    
                    if (colorDisplay.isNotBlank()) {
                        Text(
                            text = colorDisplay,
                            fontSize = 14.sp,
                            color = DarkGrey.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                    // Category-specific info row
                    Row {
                        // Show yarn weight or hook/needle size
                        if (isYarn && item.weight.isNotBlank()) {
                            Text(
                                text = item.weight,
                                fontSize = 13.sp,
                                color = DarkGrey.copy(alpha = 0.7f)
                            )
                        }
                        if (isHookOrNeedle && item.size.isNotBlank()) {
                            Text(
                                text = item.size,
                                fontSize = 13.sp,
                                color = DarkGrey.copy(alpha = 0.7f)
                            )
                        }
                        if (item.material.isNotBlank()) {
                            if ((isYarn && item.weight.isNotBlank()) || (isHookOrNeedle && item.size.isNotBlank())) {
                                Text(
                                    text = " • ",
                                    fontSize = 13.sp,
                                    color = DarkGrey.copy(alpha = 0.7f)
                                )
                            }
                            Text(
                                text = item.material,
                                fontSize = 13.sp,
                                color = DarkGrey.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
                
                // Fiber content for yarn
                if (isYarn && item.fiber.isNotBlank()) {
                    Text(
                        text = item.fiber,
                        fontSize = 13.sp,
                        color = DarkGrey.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                
                // Location and additional info row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (item.location.isNotBlank()) {
                        Text(
                            text = "📍 ${item.location}",
                            fontSize = 12.sp,
                            color = DarkGrey.copy(alpha = 0.6f)
                        )
                    }
                    
                    // Show yardage for yarn
                    if (isYarn && item.yardage > 0) {
                        Text(
                            text = "${item.yardage} yds",
                            fontSize = 12.sp,
                            color = DarkGrey.copy(alpha = 0.6f)
                        )
                    }
                }
                
                // Date added
                Text(
                    text = formatDate(item.dateAdded),
                    fontSize = 11.sp,
                    color = DarkGrey.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            // Quantity badge
            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Teal.copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.quantity.toString(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Teal
                    )
                    Text(
                        text = if (item.quantity == 1) "item" else "items",
                        fontSize = 10.sp,
                        color = Teal.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    return dateFormatter.format(Date(timestamp))
}
