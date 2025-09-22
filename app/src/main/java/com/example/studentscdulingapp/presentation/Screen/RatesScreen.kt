package com.example.studentscdulingapp.presentation.Screen

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Data class for recycle items
data class RecycleItem(
    val name: String,
    val category: String,
    val pricePerKg: Double,
    val unit: String = "kg",
    val icon: ImageVector = Icons.Default.Recycling,
    val color: Color = Color(0xFF4CAF50)
)

@SuppressLint("SuspiciousIndentation")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatesScreen() {
    // Sample data for recycle items
    var recycleItems = listOf(
        RecycleItem("Paper", "Paper Products", 8.0, "kg", Icons.Default.Recycling, Color(0xFF2196F3)),
        RecycleItem("Cardboard", "Paper Products", 5.0, "kg", Icons.Default.Recycling, Color(0xFF795548)),
        RecycleItem("Plastic Bottles", "Plastic", 12.0, "kg", Icons.Default.Recycling, Color(0xFF4CAF50)),
        RecycleItem("Aluminum Cans", "Metal", 45.0, "kg", Icons.Default.Recycling, Color(0xFFFF9800)),
        RecycleItem("Steel Cans", "Metal", 25.0, "kg", Icons.Default.Recycling, Color(0xFF607D8B)),
        RecycleItem("Glass Bottles", "Glass", 3.0, "kg", Icons.Default.Recycling, Color(0xFF009688)),
        RecycleItem("Copper Wire", "Metal", 180.0, "kg", Icons.Default.Recycling, Color(0xFFE91E63)),
        RecycleItem("Brass Items", "Metal", 120.0, "kg", Icons.Default.Recycling, Color(0xFFFFEB3B)),
        RecycleItem("Newspaper", "Paper Products", 6.0, "kg", Icons.Default.Recycling, Color(0xFF9C27B0)),
        RecycleItem("Mixed Plastic", "Plastic", 8.0, "kg", Icons.Default.Recycling, Color(0xFF00BCD4))
    )


        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Header()
            }

            items(recycleItems) { item ->
                RecycleItemCard(item = item)
            }

            item {
                // Bottom spacing
                Box(modifier = Modifier.padding(16.dp))
            }
        }
    }


@Composable
fun Header() {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color(0xFFACD7EA)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Money,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.padding(end = 8.dp)
                )
                androidx.compose.material3.Text(
                    text = "Check Rates",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            androidx.compose.material3.Text(
                text = "Check rates of all recycle material",
                fontSize = 16.sp,
                color = Color.Black,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun RecycleItemCard(item: RecycleItem) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon with background color
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = item.color.copy(alpha = 0.1f)
                ),
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.color,
                    modifier = Modifier.padding(12.dp)
                )
            }

            // Item details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                androidx.compose.material3.Text(
                    text = item.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                androidx.compose.material3.Text(
                    text = item.category,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Price
            Column(
                horizontalAlignment = Alignment.End
            ) {
                androidx.compose.material3.Text(
                    text = "₹${item.pricePerKg}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50)
                )
                androidx.compose.material3.Text(
                    text = "per ${item.unit}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

