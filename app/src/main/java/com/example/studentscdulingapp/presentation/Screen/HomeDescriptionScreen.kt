package com.example.studentscdulingapp.presentation.Screen

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.studentscdulingapp.Domain.Model.Description as UserDescription
import com.example.studentscdulingapp.Domain.Model.UserDetailParent
import com.example.studentscdulingapp.presentation.ViewModel.ProjectViewModel

// ✅ Helper to decode Base64 into Bitmap
fun decodeBase64ToBitmap(base64Str: String): Bitmap? {
    return try {
        val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    } catch (e: Exception) {
        null
    }
}

@Composable
fun DescriptionsScreen(viewModel: ProjectViewModel = hiltViewModel()) {
    val uiState by viewModel.showalldataState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.showalldata()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        DescriptionHeader()

        when {
            uiState.isLoading -> LoadingContent()
            uiState.error != null -> ErrorContent(
                message = uiState.error.toString(),
                onRetry = { viewModel.showalldata() }
            )
            else -> {
                val allDescriptions = extractDescriptionsFromUserDetailParent(uiState.data)
                if (allDescriptions.isEmpty()) EmptyDescriptionsContent()
                else {
                    Column {
                        DescriptionStats(
                            totalUsers = uiState.data.size,
                            totalDescriptions = allDescriptions.size
                        )
                        DescriptionsContent(descriptions = allDescriptions)
                    }
                }
            }
        }
    }
}

@Composable
fun DescriptionHeader() {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFACD7EA))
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
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "All Descriptions",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            Text(
                text = "View all user descriptions and images",
                fontSize = 16.sp,
                color = Color.Black,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun DescriptionStats(totalUsers: Int, totalDescriptions: Int) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFF8F9FA))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$totalUsers",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2196F3)
                )
                Text(
                    text = "Total Users",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$totalDescriptions",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50)
                )
                Text(
                    text = "Descriptions",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun DescriptionsContent(descriptions: List<DescriptionWithUser>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(descriptions) { descriptionWithUser ->
            DescriptionCard(descriptionWithUser = descriptionWithUser)
        }
    }
}

@Composable
fun DescriptionCard(descriptionWithUser: DescriptionWithUser) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // User info
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color(0xFF666666),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = descriptionWithUser.userName.ifEmpty { "Anonymous User" },
                        fontSize = 14.sp,
                        color = Color(0xFF333333),
                        fontWeight = FontWeight.Medium
                    )
                    if (descriptionWithUser.userEmail.isNotEmpty()) {
                        Text(
                            text = descriptionWithUser.userEmail,
                            fontSize = 12.sp,
                            color = Color(0xFF666666)
                        )
                    }
                }
            }

            // ✅ Image handling (Base64 or URL)
            val imageData = descriptionWithUser.description.image
            if (imageData.isNotEmpty()) {
                if (imageData.startsWith("http")) {
                    // Case 1: URL (Firebase Storage / web)
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(imageData)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Description image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop,
                        loading = {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color(0xFFACD7EA))
                            }
                        },
                        error = {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text("Failed to load image", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    )
                } else {
                    // Case 2: Base64 string
                    val bitmap = remember(imageData) { decodeBase64ToBitmap(imageData) }
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Description image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Description text
            Text(
                text = descriptionWithUser.description.description.ifEmpty { "No description provided" },
                fontSize = 16.sp,
                color = if (descriptionWithUser.description.description.isEmpty()) Color.Gray else Color.Black,
                fontStyle = if (descriptionWithUser.description.description.isEmpty()) androidx.compose.ui.text.font.FontStyle.Italic else null,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
fun LoadingContent() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Color(0xFFACD7EA), modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Loading descriptions...", fontSize = 16.sp, color = Color.Gray)
        }
    }
}

@Composable
fun EmptyDescriptionsContent() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Icon(imageVector = Icons.Default.Description, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "No descriptions found", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text(text = "There are no descriptions to display at the moment.", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
fun ErrorContent(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Icon(imageVector = Icons.Default.Error, contentDescription = null, tint = Color.Red, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Error loading descriptions", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Red)
            Text(text = message, fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp), maxLines = 3, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFACD7EA), contentColor = Color.Black)) {
                Text(text = "Retry")
            }
        }
    }
}

data class DescriptionWithUser(
    val userName: String,
    val userEmail: String,
    val userPhone: String,
    val userId: String,
    val description: UserDescription
)

fun extractDescriptionsFromUserDetailParent(userDetailParentList: List<UserDetailParent>): List<DescriptionWithUser> {
    val allDescriptions = mutableListOf<DescriptionWithUser>()
    userDetailParentList.forEach { userDetailParent ->
        if (userDetailParent.userData.description.isNotEmpty()) {
            userDetailParent.userData.description.forEach { description ->
                if (description.image.isNotEmpty() || description.description.isNotEmpty()) {
                    allDescriptions.add(
                        DescriptionWithUser(
                            userName = userDetailParent.userData.name,
                            userEmail = userDetailParent.userData.email,
                            userPhone = userDetailParent.userData.phone,
                            userId = userDetailParent.nodeId,
                            description = description
                        )
                    )
                }
            }
        }
    }
    return allDescriptions
}
