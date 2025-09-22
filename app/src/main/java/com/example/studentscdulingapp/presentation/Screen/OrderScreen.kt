package com.example.studentscdulingapp.presentation.Screen

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.studentscdulingapp.Domain.Model.*
import com.example.studentscdulingapp.presentation.ViewModel.ProjectViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    viewModel: ProjectViewModel = hiltViewModel(),
    firebaseAuth: FirebaseAuth
) {
    val uiState by viewModel.getuserdatastate.collectAsState()
    var selectedTabIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.getUser(firebaseAuth.currentUser?.uid ?: "")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(5.dp)
    ) {
        // Tabs
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { selectedTabIndex = 0 },
                text = { Text("Garbage Orders") }
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { selectedTabIndex = 1 },
                text = { Text("Recycle Orders") }
            )
        }

        // ✅ Proper state handling
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            uiState.isError != null -> {
                ErrorState(
                    message = uiState.isError.toString(),
                    onRetry = { viewModel.getUser(firebaseAuth.currentUser?.uid ?: "") }
                )
            }

            uiState.userData != null -> {
                val userDetailParent = uiState.userData
                when (selectedTabIndex) {
                    0 -> {
                        val garbageOrders = userDetailParent?.userData?.garbageSchedules?.mapIndexed { index, schedule ->
                            GarbageScheduleParent(
                                nodeId = "${userDetailParent.nodeId}_garbage_$index",
                                garbageSchedule = schedule
                            )
                        }
                        GarbageOrdersList(orders = garbageOrders!!, onOrderClick = { })
                    }
                    1 -> {
                        val recycleOrders = userDetailParent?.userData?.recycleSchedule?.mapIndexed { index, schedule ->
                            RecycleSchduleParent(
                                nodeId = "${userDetailParent.nodeId}_recycle_$index",
                                recycleSchduleParent = schedule
                            )
                        }
                        RecycleOrdersList(orders = recycleOrders!!, onOrderClick = { })
                    }
                }
            }

            else -> {
                ErrorState(
                    message = "No data available",
                    onRetry = { viewModel.getUser(firebaseAuth.currentUser?.uid ?: "") }
                )
            }
        }
    }
}


@Composable
fun GarbageOrdersList(
    orders: List<GarbageScheduleParent>,
    onOrderClick: (GarbageScheduleParent) -> Unit
) {
    if (orders.isEmpty()) {
        EmptyState(
            icon = Icons.Default.Delete,
            message = "No garbage orders found",
            description = "Your garbage collection requests will appear here"
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(orders) { order ->
                GarbageOrderCard(order = order, onClick = { onOrderClick(order) })
            }
        }
    }
}

@Composable
fun RecycleOrdersList(
    orders: List<RecycleSchduleParent>,
    onOrderClick: (RecycleSchduleParent) -> Unit
) {
    if (orders.isEmpty()) {
        EmptyState(
            icon = Icons.Default.Refresh,
            message = "No recycle orders found",
            description = "Your recycling requests will appear here"
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(orders) { order ->
                RecycleOrderCard(order = order, onClick = { onOrderClick(order) })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GarbageOrderCard(
    order: GarbageScheduleParent,
    onClick: () -> Unit
) {
    val garbageSchedule = order.garbageSchedule

    // ✅ Decode safely with remember
    val bitmap = remember(garbageSchedule.imageBase64) {
        try {
            if (garbageSchedule.imageBase64.isNotEmpty()) {
                val decodedBytes = Base64.decode(garbageSchedule.imageBase64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Garbage Collection", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    OrderInfoRow(Icons.Default.DateRange, "Date", garbageSchedule.date.ifEmpty { "Not specified" })
                    OrderInfoRow(Icons.Default.Schedule, "Time", garbageSchedule.time.ifEmpty { "Not specified" })
                    OrderInfoRow(Icons.Default.LocationOn, "Address", garbageSchedule.address.ifEmpty { "Not specified" })
                }
                StatusBadge(status = garbageSchedule.approvestatus)
            }

            // ✅ Show image safely
            if (bitmap != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Garbage image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else if (garbageSchedule.imageBase64.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Image unavailable", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecycleOrderCard(
    order: RecycleSchduleParent,
    onClick: () -> Unit
) {
    val recycleSchedule = order.recycleSchduleParent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        RecycleTypeIcon(type = recycleSchedule.recycletype)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            recycleSchedule.recycletype.ifEmpty { "Unknown Type" },
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    OrderInfoRow(Icons.Default.DateRange, "Date", recycleSchedule.selectdate.ifEmpty { "Not specified" })
                    OrderInfoRow(Icons.Default.Schedule, "Time", recycleSchedule.selecttime.ifEmpty { "Not specified" })
                    OrderInfoRow(Icons.Default.LocationOn, "Address", recycleSchedule.selectaddress.ifEmpty { "Not specified" })
                }
                StatusBadge(status = recycleSchedule.approvestatus)
            }
        }
    }
}

@Composable
fun OrderInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = value, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun StatusBadge(status: String) {
    val (backgroundColor, textColor) = when (status.lowercase()) {
        "approved" -> Color(0xFF4CAF50) to Color.White
        "rejected" -> Color(0xFFF44336) to Color.White
        "pending" -> Color(0xFFFF9800) to Color.White
        else -> Color(0xFF9E9E9E) to Color.White
    }

    Box(
        modifier = Modifier
            .background(backgroundColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(text = status.ifEmpty { "Pending" }, color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun RecycleTypeIcon(type: String) {
    val icon = when (type.lowercase()) {
        "plastic" -> Icons.Default.Recycling
        "paper" -> Icons.Default.Description
        "glass" -> Icons.Default.LocalDrink
        "metal" -> Icons.Default.Hardware
        "cardboard" -> Icons.Default.Inventory2
        "electronics" -> Icons.Default.ElectricalServices
        else -> Icons.Default.Recycling
    }

    val iconColor = when (type.lowercase()) {
        "plastic" -> Color(0xFF2196F3)
        "paper" -> Color(0xFF4CAF50)
        "glass" -> Color(0xFF00BCD4)
        "metal" -> Color(0xFF9E9E9E)
        "cardboard" -> Color(0xFFFF9800)
        "electronics" -> Color(0xFF9C27B0)
        else -> MaterialTheme.colorScheme.primary
    }

    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
}

@Composable
fun EmptyState(icon: androidx.compose.ui.graphics.vector.ImageVector, message: String, description: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.padding(32.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = message, fontSize = 18.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = description, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.padding(32.dp)) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Error", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = message, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Retry")
            }
        }
    }
}
