package com.example.supplynestinventory.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.supplynestinventory.ui.theme.Brown
import com.example.supplynestinventory.ui.theme.DarkGrey
import com.example.supplynestinventory.ui.theme.Teal

@Composable
fun SupplyNestHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        // Logo: Teal yarn ball in brown nest
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Brown),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Teal)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // App name
        Text(
            text = "SupplyNest",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGrey
        )
    }
}

