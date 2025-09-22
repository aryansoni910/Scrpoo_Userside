package com.example.studentscdulingapp.presentation.Screen

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*
import androidx.compose.foundation.lazy.items
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.studentscdulingapp.Common.LocationResult
import com.example.studentscdulingapp.Domain.Model.RecycleSchduleParent
import com.example.studentscdulingapp.Domain.Model.RecycleSchedule
import com.example.studentscdulingapp.Domain.Model.RecycleType
import com.example.studentscdulingapp.presentation.ViewModel.LocationHelper
import com.example.studentscdulingapp.presentation.ViewModel.ProjectViewModel
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun RecycleScreen(viewModel: ProjectViewModel = hiltViewModel(), firebaseAuth: FirebaseAuth) {

    val context = LocalContext.current
    val userId = firebaseAuth.currentUser?.uid ?: ""

    val calendar = Calendar.getInstance()
    val scope = rememberCoroutineScope()
    var showTypeDialog by remember { mutableStateOf(false) }
    var selecttype by rememberSaveable { mutableStateOf("") }
    val addrecycleschedule by viewModel.recycleschedulestate.collectAsState()

    val recycleTypes = remember {
        listOf(
            RecycleType("Plastic", "Bottles, containers, bags") to Icons.Default.LocalDrink,
            RecycleType("Paper", "Newspapers, cardboard, magazines") to Icons.Default.Description,
            RecycleType("Glass", "Bottles, jars, containers") to Icons.Default.LocalBar,
            RecycleType("Metal", "Cans, aluminum, steel") to Icons.Default.BuildCircle,
            RecycleType("Electronics", "Phones, computers, batteries") to Icons.Default.PhoneAndroid,
            RecycleType("Organic", "Food waste, garden waste") to Icons.Default.Eco
        )
    }

    // Location helper
    val locationHelper = remember { LocationHelper(context) }

    // Permission state
    val locationPermissions = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    // State for selected values
    var selectedDate by rememberSaveable { mutableStateOf("") }
    var selectedTime by rememberSaveable { mutableStateOf("") }
    var selectedAddress by rememberSaveable { mutableStateOf("") }
    var isLoadingLocation by remember { mutableStateOf(false) }

    // Animation states
    var isFormComplete by remember { mutableStateOf(false) }
    var showSuccessAnimation by remember { mutableStateOf(false) }

    // Bottom sheet state
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAddressSheet by remember { mutableStateOf(false) }

    // Update form completion state
    LaunchedEffect(selecttype, selectedDate, selectedTime, selectedAddress) {
        isFormComplete = selecttype.isNotEmpty() && selectedDate.isNotEmpty() &&
                selectedTime.isNotEmpty() && selectedAddress.isNotEmpty()
    }

    // Handle back press when bottom sheet is shown
    BackHandler(enabled = showAddressSheet) {
        scope.launch {
            sheetState.hide()
        }.invokeOnCompletion {
            if (it == null) showAddressSheet = false
        }
    }

    var hasShownSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(addrecycleschedule.recyclescheduledata) {
        val data = addrecycleschedule.recyclescheduledata
        if (!data.isNullOrEmpty() && !hasShownSuccess) {
            showSuccessAnimation = true
            hasShownSuccess = true
            delay(2000)
            showSuccessAnimation = false
            Toast.makeText(context, "Schedule saved successfully!", Toast.LENGTH_SHORT).show()

            // Reset form fields
            selecttype = ""
            selectedTime = ""
            selectedAddress = ""
            selectedDate = ""

            // Reset the data in ViewModel to prevent re-trigger
            viewModel.clearRecycleScheduleData()
        }
    }




    LaunchedEffect(addrecycleschedule.error) {
        addrecycleschedule.error?.let {
            if (it.isNotEmpty()) {
                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            }
        }
    }

    if (addrecycleschedule.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1B5E20),
                            Color(0xFF2E7D32)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            LoadingAnimation()
        }
    } else {
        // Function to get current location
        @SuppressLint("MissingPermission")
        fun getCurrentLocation() {
            if (locationPermissions.allPermissionsGranted) {
                isLoadingLocation = true
                scope.launch {
                    try {
                        when (val result = locationHelper.getCurrentLocation()) {
                            is LocationResult.Success -> {
                                val address = locationHelper.getAddressFromLocation(result.location)
                                selectedAddress = address
                                Toast.makeText(context, "Location found!", Toast.LENGTH_SHORT).show()
                            }
                            is LocationResult.Error -> {
                                Toast.makeText(context, "Error: ${result.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error getting location: ${e.message}", Toast.LENGTH_LONG).show()
                    } finally {
                        isLoadingLocation = false
                    }
                }
            } else {
                locationPermissions.launchMultiplePermissionRequest()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1B5E20),
                            Color(0xFF2E7D32),
                            Color(0xFF388E3C)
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
                    // Progress Indicator
                    ProgressIndicator(
                        selecttype = selecttype,
                        selectedDate = selectedDate,
                        selectedTime = selectedTime,
                        selectedAddress = selectedAddress
                    )
                }

                item {
                    // Type Selection Card
                    EnhancedActionCard(
                        title = "Recycle Type",
                        subtitle = if (selecttype.isEmpty()) "Choose what to recycle" else selecttype,
                        icon = Icons.Default.Category,
                        isSelected = selecttype.isNotEmpty(),
                        onClick = { showTypeDialog = true }
                    )
                }

                item {
                    // Date Selection Card
                    EnhancedActionCard(
                        title = "Collection Date",
                        subtitle = if (selectedDate.isEmpty()) "Pick a date" else selectedDate,
                        icon = Icons.Default.CalendarMonth,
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
                }

                item {
                    // Time Selection Card
                    EnhancedActionCard(
                        title = "Collection Time",
                        subtitle = if (selectedTime.isEmpty()) "Set preferred time" else selectedTime,
                        icon = Icons.Default.Schedule,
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
                }

                item {
                    // Address Selection Card
                    EnhancedActionCard(
                        title = "Pickup Address",
                        subtitle = if (selectedAddress.isEmpty()) "Set pickup location" else selectedAddress,
                        icon = Icons.Default.LocationOn,
                        isSelected = selectedAddress.isNotEmpty(),
                        onClick = { showAddressSheet = true }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))

                    // Submit Button
                    AnimatedSubmitButton(
                        isEnabled = isFormComplete,
                        isLoading = addrecycleschedule.isLoading,
                        onClick = {
                            val schedule = RecycleSchedule(
                                recycletype = selecttype,
                                selectdate = selectedDate,
                                selectaddress = selectedAddress,
                                selecttime = selectedTime
                            )
                            val scheduleParent = RecycleSchduleParent(userId, schedule)
                            viewModel.recycleschedule(scheduleParent)
                        }
                    )
                }
            }

            // Success Animation Overlay
            AnimatedVisibility(
                visible = showSuccessAnimation,
                enter = scaleIn(animationSpec = tween(500)) + fadeIn(),
                exit = scaleOut(animationSpec = tween(500)) + fadeOut()
            ) {
                SuccessAnimationOverlay()
            }
        }

        // Bottom sheet content
        if (showAddressSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddressSheet = false },
                sheetState = sheetState,
                containerColor = Color.White,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                EnhancedAddressSheetContent(
                    onManualAddressSaved = { address ->
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            if (it == null) showAddressSheet = false
                        }
                        selectedAddress = address
                    },
                    onCurrentLocation = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            if (it == null) showAddressSheet = false
                        }
                        getCurrentLocation()
                    },
                    isLoadingLocation = isLoadingLocation
                )
            }
        }

        // Type Selection Dialog
        if (showTypeDialog) {
            EnhancedTypeDialog(
                types = recycleTypes,
                onTypeSelected = { selectedType ->
                    selecttype = selectedType.name
                    showTypeDialog = false
                },
                onDismiss = { showTypeDialog = false }
            )
        }
    }
}

@Composable
private fun HeaderSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Recycling,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Schedule Pickup",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )

        Text(
            text = "Choose your recycling preferences",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = Color.White.copy(alpha = 0.8f)
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ProgressIndicator(
    selecttype: String,
    selectedDate: String,
    selectedTime: String,
    selectedAddress: String
) {
    val completedSteps = listOf(selecttype, selectedDate, selectedTime, selectedAddress)
        .count { it.isNotEmpty() }
    val progress by animateFloatAsState(
        targetValue = completedSteps / 4f,
        animationSpec = tween(durationMillis = 500)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Progress",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                Text(
                    text = "$completedSteps/4 complete",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.9f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFF66BB6A),
                trackColor = Color.White.copy(alpha = 0.3f)
            )
        }
    }
}

@Composable
private fun EnhancedActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val cardColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.9f),
        animationSpec = tween(300)
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF4CAF50) else Color.Transparent,
        animationSpec = tween(300)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .shadow(
                elevation = if (isSelected) 8.dp else 4.dp,
                shape = RoundedCornerShape(20.dp)
            )
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = if (isSelected) Color(0xFF4CAF50) else Color(0xFFE8F5E8)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.padding(14.dp),
                    tint = if (isSelected) Color.White else Color(0xFF2E7D32)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1B5E20)
                    )
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isSelected) Color(0xFF4CAF50) else Color.Gray
                    ),
                    maxLines = 2
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun AnimatedSubmitButton(
    isEnabled: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val buttonColor by animateColorAsState(
        targetValue = if (isEnabled) Color(0xFF4CAF50) else Color.Gray,
        animationSpec = tween(300)
    )

    ElevatedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 4.dp),
        enabled = isEnabled && !isLoading,
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = buttonColor,
            contentColor = Color.White,
            disabledContainerColor = Color.Gray,
            disabledContentColor = Color.White.copy(alpha = 0.7f)
        ),
        elevation = ButtonDefaults.elevatedButtonElevation(
            defaultElevation = if (isEnabled) 8.dp else 2.dp
        ),
        shape = RoundedCornerShape(30.dp)
    ) {
        AnimatedVisibility(
            visible = isLoading,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = Color.White
            )
        }

        AnimatedVisibility(
            visible = !isLoading,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Schedule Pickup",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun EnhancedTypeDialog(
    types: List<Pair<RecycleType, ImageVector>>,
    onTypeSelected: (RecycleType) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Select Recycle Type",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B5E20)
                )
            )
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 400.dp)
            ) {
                items(types) { (type, icon) ->
                    EnhancedTypeSelectionItem(
                        type = type,
                        icon = icon,
                        onTypeSelected = onTypeSelected
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    color = Color(0xFF1B5E20),
                    fontWeight = FontWeight.Medium
                )
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun EnhancedTypeSelectionItem(
    type: RecycleType,
    icon: ImageVector,
    onTypeSelected: (RecycleType) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTypeSelected(type) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = Color(0xFF4CAF50)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.padding(8.dp),
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = type.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1B5E20)
                    )
                )
                Text(
                    text = type.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF558B2F)
                    )
                )
            }
        }
    }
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
        Text(
            text = "Select Address",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B5E20)
            ),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)
        )

        EnhancedSheetRow(
            text = "Enter Address Manually",
            subtitle = "Type your pickup address",
            icon = Icons.Default.Edit,
            onClick = { showManualDialog = true }
        )

        Spacer(modifier = Modifier.height(8.dp))

        EnhancedSheetRow(
            text = if (isLoadingLocation) "Getting location..." else "Use Current Location",
            subtitle = if (isLoadingLocation) "Please wait..." else "Automatically detect your location",
            icon = Icons.Default.GpsFixed,
            onClick = if (isLoadingLocation) { {} } else onCurrentLocation,
            enabled = !isLoadingLocation,
            showLoading = isLoadingLocation
        )
    }

    if (showManualDialog) {
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (manualAddress.trim().isNotEmpty()) {
                            onManualAddressSaved(manualAddress.trim())
                            showManualDialog = false
                            manualAddress = ""
                        }
                    }
                ) {
                    Text("Save", color = Color(0xFF4CAF50), fontWeight = FontWeight.Medium)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showManualDialog = false
                    manualAddress = ""
                }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            title = {
                Text(
                    "Enter Address",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                )
            },
            text = {
                OutlinedTextField(
                    value = manualAddress,
                    onValueChange = { manualAddress = it },
                    placeholder = { Text("Enter your pickup address") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
private fun EnhancedSheetRow(
    text: String,
    subtitle: String,
    icon: ImageVector,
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
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = if (enabled) Color(0xFF4CAF50).copy(alpha = 0.1f) else Color.Gray.copy(alpha = 0.1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp),
                    tint = if (enabled) Color(0xFF4CAF50) else Color.Gray
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = if (enabled) Color.Black else Color.Gray
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (enabled) Color.Gray else Color.Gray.copy(alpha = 0.7f)
                    )
                )
            }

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
                    tint = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun LoadingAnimation() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            strokeWidth = 4.dp,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Scheduling your pickup...",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
private fun SuccessAnimationOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.padding(32.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Success Icon with animated background
                Box(
                    modifier = Modifier.size(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = CircleShape,
                        color = Color(0xFF4CAF50)
                    ) {}

                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Success!",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Your pickup has been scheduled",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }
    }
}