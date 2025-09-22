package com.example.studentscdulingapp.presentation.Screen

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.example.studentscdulingapp.R
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.location.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.*
import kotlin.coroutines.resume
import com.example.studentscdulingapp.Common.LocationResult
import com.example.studentscdulingapp.Common.ResultState
import com.example.studentscdulingapp.Domain.Model.GarbageSchedule
import com.example.studentscdulingapp.Domain.Model.GarbageScheduleParent
import com.example.studentscdulingapp.Domain.Model.Location
import com.example.studentscdulingapp.presentation.ViewModel.LocationHelper
import com.example.studentscdulingapp.presentation.ViewModel.ProjectViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun GarbageScreen(viewModel: ProjectViewModel = hiltViewModel(), firebaseAuth: FirebaseAuth) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val scope = rememberCoroutineScope()
    val userId = firebaseAuth.currentUser?.uid ?: ""
    val garbageState by viewModel.garbageScheduleState.collectAsState()

    // Animation states
    val infiniteTransition = rememberInfiniteTransition(label = "infinite")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // Color scheme
    val primaryGreen = Color(0xFF4CAF50)
    val lightGreen = Color(0xFF81C784)
    val darkGreen = Color(0xFF2E7D32)
    val accentOrange = Color(0xFFFF9800)
    val backgroundGray = Color(0xFFF5F5F5)

    val mediaPermission = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.READ_MEDIA_IMAGES
        )
    )

    val selectedImageUri = remember { mutableStateOf<Uri?>(null) }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri.value = uri
    }

    val locationHelper = remember { LocationHelper(context) }

    val locationPermissions = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    var selectedDate by rememberSaveable { mutableStateOf("") }
    var selectedTime by rememberSaveable { mutableStateOf("") }
    var selectedAddress by rememberSaveable { mutableStateOf("") }
    var isLoadingLocation by remember { mutableStateOf(false) }
    var showRewardDialog by remember { mutableStateOf(false) }
    var earnedReward by remember { mutableStateOf(0) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAddressSheet by remember { mutableStateOf(false) }

    var lastProcessedDataSize by remember { mutableStateOf(0) }
    var isSubmitting by remember { mutableStateOf(false) }
    var lastSubmissionTime by remember { mutableStateOf(0L) }

    BackHandler(enabled = showAddressSheet) {
        scope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            if (it == null) showAddressSheet = false
        }
    }

    LaunchedEffect(garbageState.data?.length, isSubmitting) {
        val currentTime = System.currentTimeMillis()
        val currentDataSize = garbageState.data?.length ?: 0

        if (isSubmitting &&
            !garbageState.isLoading &&
            currentDataSize > lastProcessedDataSize &&
            currentTime - lastSubmissionTime > 400000) {

            Toast.makeText(context, "Schedule saved successfully!", Toast.LENGTH_SHORT).show()
            showRewardDialog = true
            lastSubmissionTime = currentTime

            selectedImageUri.value = null
            selectedTime = ""
            selectedAddress = ""
            selectedDate = ""

            isSubmitting = false
        }

        lastProcessedDataSize = currentDataSize
    }

    var lastError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(garbageState.error) {
        val currentError = garbageState.error
        if (currentError != null &&
            currentError.isNotEmpty() &&
            currentError != lastError) {
            Toast.makeText(context, currentError, Toast.LENGTH_SHORT).show()
            lastError = currentError
            isSubmitting = false
        }
    }

    // Enhanced Reward Dialog
    if (showRewardDialog) {
        AnimatedRewardDialog(
            earnedReward = earnedReward,
            onDismiss = { showRewardDialog = false }
        )
    }

    if (garbageState.isLoading) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(backgroundGray, Color.White)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .rotate(rotationAngle)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Loading",
                        tint = primaryGreen,
                        modifier = Modifier.size(80.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Loading...",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = darkGreen,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    } else {

        @SuppressLint("MissingPermission")
        fun getCurrentLocation() {
            if (locationPermissions.allPermissionsGranted) {
                isLoadingLocation = true
                scope.launch {
                    try {
                        when (val result = locationHelper.getCurrentLocation()) {
                            is com.example.studentscdulingapp.Common.LocationResult.Success -> {
                                val address = locationHelper.getAddressFromLocation(result.location)
                                selectedAddress = address
                                Toast.makeText(context, "Location found!", Toast.LENGTH_SHORT)
                                    .show()
                            }
                            is com.example.studentscdulingapp.Common.LocationResult.Error -> {
                                Toast.makeText(
                                    context,
                                    "Error: ${result.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Error getting location: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    } finally {
                        isLoadingLocation = false
                    }
                }
            } else {
                locationPermissions.launchMultiplePermissionRequest()
            }
        }

        if (showAddressSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddressSheet = false },
                sheetState = sheetState,
                containerColor = Color.White,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .width(40.dp)
                            .height(4.dp)
                            .background(
                                Color.Gray.copy(alpha = 0.3f),
                                RoundedCornerShape(2.dp)
                            )
                    )
                }
            ) {
                EnhancedAddressSheetContent(
                    onManualAddressSaved = { address ->
                        scope.launch {
                            sheetState.hide()
                        }.invokeOnCompletion {
                            if (it == null) showAddressSheet = false
                        }
                        selectedAddress = address
                    },
                    onCurrentLocation = {
                        scope.launch {
                            sheetState.hide()
                        }.invokeOnCompletion {
                            if (it == null) showAddressSheet = false
                        }
                        getCurrentLocation()
                    },
                    isLoadingLocation = isLoadingLocation
                )
            }
        }

        // Main Content with Gradient Background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            lightGreen.copy(alpha = 0.1f),
                            backgroundGray,
                            Color.White
                        )
                    )
                )
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // Header Section
                    HeaderSection()
                }

                item {
                    // Enhanced Image Picker
                    EnhancedImagePicker(
                        selectedImageUri = selectedImageUri.value,
                        onImageClick = {
                            if (mediaPermission.allPermissionsGranted) {
                                pickImageLauncher.launch("image/*")
                            } else {
                                mediaPermission.launchMultiplePermissionRequest()
                            }
                        }
                    )
                }

                item {
                    // Enhanced Selection Cards
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        EnhancedActionCard(
                            icon = Icons.Default.DateRange,
                            title = "Date",
                            value = selectedDate.ifEmpty { "Select pickup date" },
                            isSelected = selectedDate.isNotEmpty(),
                            onClick = {
                                DatePickerDialog(
                                    context,
                                    { _, year, month, dayOfMonth ->
                                        selectedDate = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                                    },
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                        )

                        EnhancedActionCard(
                            icon = Icons.Default.Schedule,
                            title = "Time",
                            value = selectedTime.ifEmpty { "Select pickup time" },
                            isSelected = selectedTime.isNotEmpty(),
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute ->
                                        selectedTime = String.format("%02d:%02d", hour, minute)
                                    },
                                    calendar.get(Calendar.HOUR_OF_DAY),
                                    calendar.get(Calendar.MINUTE),
                                    true
                                ).show()
                            }
                        )

                        EnhancedActionCard(
                            icon = Icons.Default.LocationOn,
                            title = "Address",
                            value = selectedAddress.ifEmpty { "Select pickup address" },
                            isSelected = selectedAddress.isNotEmpty(),
                            onClick = { showAddressSheet = true }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                item {
                    // Enhanced Submit Button
                    EnhancedSubmitButton(
                        isEnabled = selectedDate.isNotEmpty() &&
                                selectedTime.isNotEmpty() &&
                                selectedAddress.isNotEmpty() &&
                                selectedImageUri.value != null &&
                                !isSubmitting,
                        isLoading = isSubmitting || garbageState.isLoading,
                        onClick = {
                            if (selectedDate.isNotEmpty() &&
                                selectedTime.isNotEmpty() &&
                                selectedAddress.isNotEmpty() &&
                                selectedImageUri.value != null &&
                                !isSubmitting) {

                                isSubmitting = true
                                earnedReward = (10..100).random()

                                val schedule = GarbageSchedule(
                                    date = selectedDate,
                                    time = selectedTime,
                                    address = selectedAddress,
                                    reward = earnedReward
                                )

                                val parent = GarbageScheduleParent(
                                    nodeId = userId,
                                    garbageSchedule = schedule
                                )

                                viewModel.submitGarbageSchedule(parent, selectedImageUri.value!!, context)
                            } else {
                                val missingFields = mutableListOf<String>()
                                if (selectedDate.isEmpty()) missingFields.add("Date")
                                if (selectedTime.isEmpty()) missingFields.add("Time")
                                if (selectedAddress.isEmpty()) missingFields.add("Address")
                                if (selectedImageUri.value == null) missingFields.add("Image")

                                Toast.makeText(
                                    context,
                                    "Please select: ${missingFields.joinToString(", ")}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
private fun HeaderSection() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Schedule Pickup",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Help keep our environment clean!",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = Color(0xFF666666)
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun EnhancedImagePicker(
    selectedImageUri: Uri?,
    onImageClick: () -> Unit
) {
    val scale by remember { mutableStateOf(Animatable(1f)) }

    LaunchedEffect(selectedImageUri) {
        if (selectedImageUri != null) {
            scale.animateTo(1.1f, tween(200))
            scale.animateTo(1f, tween(200))
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .scale(scale.value)
            .clickable { onImageClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selectedImageUri != null) Color.White else Color(0xFFF8F9FA)
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (selectedImageUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(selectedImageUri),
                    contentDescription = "Selected Image",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )

                // Overlay for replacing image
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(36.dp)
                        .background(
                            Color.Black.copy(alpha = 0.6f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Image",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                Color(0xFF4CAF50).copy(alpha = 0.1f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Add Photo",
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Add Photo",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF4CAF50)
                        )
                    )
                    Text(
                        text = "Tap to capture or select",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF666666)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun EnhancedActionCard(
    icon: ImageVector,
    title: String,
    value: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val animatedScale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.98f,
        animationSpec = spring(dampingRatio = 0.7f),
        label = "scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(animatedScale)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(if (isSelected) 8.dp else 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFF4CAF50) else Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (isSelected)
                            Color.White.copy(alpha = 0.2f)
                        else
                            Color(0xFF4CAF50).copy(alpha = 0.1f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isSelected) Color.White else Color(0xFF4CAF50),
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) Color.White else Color(0xFF2E7D32)
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isSelected)
                            Color.White.copy(alpha = 0.9f)
                        else
                            Color(0xFF666666)
                    )
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Select",
                tint = if (isSelected) Color.White else Color(0xFF666666),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun EnhancedSubmitButton(
    isEnabled: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "button")
    val shimmer by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        enabled = isEnabled,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isEnabled) Color(0xFF4CAF50) else Color(0xFFCCCCCC),
            disabledContainerColor = Color(0xFFCCCCCC)
        ),
        elevation = ButtonDefaults.elevatedButtonElevation(
            defaultElevation = 8.dp,
            pressedElevation = 12.dp,
            disabledElevation = 0.dp
        )
    ) {
        if (isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Scheduling...",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Schedule Pickup",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }
    }
}

@Composable
private fun AnimatedRewardDialog(
    earnedReward: Int,
    onDismiss: () -> Unit
) {
    val scale by remember { mutableStateOf(Animatable(0f)) }
    val rotation by remember { mutableStateOf(Animatable(0f)) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = spring(dampingRatio = 0.6f))
        rotation.animateTo(360f, animationSpec = tween(1000))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Awesome!", fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .scale(scale.value)
                        .rotate(rotation.value)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFD700),
                                    Color(0xFFFF9800)
                                )
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "🎉",
                        fontSize = 40.sp
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Congratulations!",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "You've earned",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "$earnedReward Points",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF6F00)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Thank you for helping keep our environment clean!",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF666666)
                    ),
                    textAlign = TextAlign.Center
                )
            }
        },
        containerColor = Color.White,
        tonalElevation = 16.dp,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun EnhancedAddressSheetContent(
    onManualAddressSaved: (String) -> Unit,
    onCurrentLocation: () -> Unit,
    isLoadingLocation: Boolean = false
) {
    var showManualDialog by remember { mutableStateOf(false) }
    var manualAddress by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = Color(0xFF4CAF50),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Select Address",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
            )
        }

        HorizontalDivider(color = Color(0xFFEEEEEE))

        // Manual Address Option
        EnhancedSheetRow(
            icon = Icons.Default.Edit,
            text = "Enter Address Manually",
            subtitle = "Type your pickup address",
            onClick = { showManualDialog = true }
        )

        HorizontalDivider(color = Color(0xFFEEEEEE))

        // Current Location Option
        EnhancedSheetRow(
            icon = Icons.Default.MyLocation,
            text = if (isLoadingLocation) "Getting location..." else "Use Current Location",
            subtitle = if (isLoadingLocation) "Please wait..." else "Use GPS to get your location",
            onClick = if (isLoadingLocation) {
                {}
            } else onCurrentLocation,
            enabled = !isLoadingLocation,
            showLoading = isLoadingLocation
        )
    }

    if (showManualDialog) {
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        if (manualAddress.trim().isNotEmpty()) {
                            onManualAddressSaved(manualAddress.trim())
                            showManualDialog = false
                            manualAddress = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text("Save", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showManualDialog = false
                    manualAddress = ""
                }) {
                    Text("Cancel", color = Color(0xFF666666))
                }
            },
            title = {
                Text(
                    "Enter Address",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                )
            },
            text = {
                Column {
                    Text(
                        "Please enter your pickup address:",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF666666)
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = manualAddress,
                        onValueChange = { manualAddress = it },
                        placeholder = { Text("e.g., 123 Main St, City, State") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF4CAF50),
                            cursorColor = Color(0xFF4CAF50)
                        )
                    )
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
private fun EnhancedSheetRow(
    icon: ImageVector,
    text: String,
    subtitle: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    showLoading: Boolean = false
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Container
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (enabled) Color(0xFF4CAF50).copy(alpha = 0.1f)
                        else Color.Gray.copy(alpha = 0.1f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) Color(0xFF4CAF50) else Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text Content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = if (enabled) Color(0xFF2E7D32) else Color.Gray
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (enabled) Color(0xFF666666) else Color.Gray
                    )
                )
            }

            // Loading or Arrow
            if (showLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                    color = Color(0xFF4CAF50)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = if (enabled) Color(0xFF666666) else Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}