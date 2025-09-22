package com.example.studentscdulingapp.presentation.Screen

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.airbnb.lottie.compose.*
import com.example.studentscdulingapp.Domain.Model.ScheduleParent
import com.example.studentscdulingapp.Domain.Model.ScheduleTime
import com.example.studentscdulingapp.R
import com.example.studentscdulingapp.presentation.ViewModel.ProjectViewModel
import com.google.firebase.auth.FirebaseAuth
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScheduleScreen(
    viewModel: ProjectViewModel = hiltViewModel(),
    navController: NavController,
    firebaseAuth: FirebaseAuth
) {
    val context = LocalContext.current
    val userId = firebaseAuth.currentUser?.uid ?: ""
    val addschedulestate by viewModel.getschedulestate.collectAsState()

    val subjectName = rememberSaveable { mutableStateOf("") }
    var startTime by rememberSaveable { mutableStateOf("") }
    var endTime by rememberSaveable { mutableStateOf("") }
    var isRevision by rememberSaveable { mutableStateOf(false) }

    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val calendar = Calendar.getInstance()

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.getscduhled))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)

    LaunchedEffect(showStartTimePicker) {
        if (showStartTimePicker) {
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    startTime = String.format("%02d:%02d", hour, minute)
                    showStartTimePicker = false
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        }
    }

    LaunchedEffect(showEndTimePicker) {
        if (showEndTimePicker) {
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    endTime = String.format("%02d:%02d", hour, minute)
                    showEndTimePicker = false
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            ).show()
        }
    }

    LaunchedEffect(addschedulestate.getscheduledata) {
        if (!addschedulestate.getscheduledata.isNullOrEmpty()) {
            Toast.makeText(context, "Schedule saved!", Toast.LENGTH_SHORT).show()
            subjectName.value = ""
            startTime = ""
            endTime = ""
            isRevision = false
        }
    }

    LaunchedEffect(addschedulestate.error) {
        addschedulestate.error?.let {
            if (it.isNotEmpty()) {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scheduling App") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF4FA4E8))
            )
        }
    ) { paddingValues ->
        if (addschedulestate.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .imePadding()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Set Schedule",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Cursive,
                        color = Color(0xFF220259)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    LottieAnimation(
                        composition = composition,
                        progress = { progress },
                        modifier = Modifier.size(100.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = subjectName.value,
                    onValueChange = { subjectName.value = it },
                    label = { Text("Subject Name") },
                    placeholder = { Text("Enter subject") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Start Time: ${startTime.ifEmpty { "Not selected" }}", Modifier.weight(1f))
                    IconButton(onClick = { showStartTimePicker = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Pick Start Time")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("End Time: ${endTime.ifEmpty { "Not selected" }}", Modifier.weight(1f))
                    IconButton(onClick = { showEndTimePicker = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Pick End Time")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Revision: ${if (isRevision) "Yes" else "No"}")
                    Switch(checked = isRevision, onCheckedChange = { isRevision = it })
                }

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = {
                        if (subjectName.value.isNotEmpty() && startTime.isNotEmpty() && endTime.isNotEmpty()) {
                            val schedule = ScheduleTime(subjectName.value, startTime, endTime)
                            val scheduleParent = ScheduleParent(userId, schedule)
                            viewModel.getscheduled(scheduleParent)
                        } else {
                            Toast.makeText(context, "Fill all fields", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4FA4E8))
                ) {
                    Text("Schedule", color = Color.White)
                }
            }
        }
    }
}
