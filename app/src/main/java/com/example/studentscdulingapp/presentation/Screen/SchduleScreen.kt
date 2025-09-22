package com.example.studentscdulingapp.presentation.Screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.TextStyle
import com.google.firebase.auth.FirebaseAuth

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun SchduleScreen() {
    var selectedScreen by remember { mutableStateOf(0) } // 0 = Garbage, 1 = Recycle

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Title

        // Toggle Buttons
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            ChoiceButton(
                label = "Garbage",
                isSelected = selectedScreen == 0,
                onClick = { selectedScreen = 0 }
            )
            Spacer(modifier = Modifier.width(12.dp))
            ChoiceButton(
                label = "Recycle",
                isSelected = selectedScreen == 1,
                onClick = { selectedScreen = 1 }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Screen Content
        when (selectedScreen) {
            0 -> GarbageScreen(firebaseAuth = FirebaseAuth.getInstance())
            1 -> RecycleScreen(firebaseAuth = FirebaseAuth.getInstance())
        }
    }
}
@Composable
fun ChoiceButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        if (isSelected) Color(0xFF447A05) else Color(0xFFE7E3E3),
        label = "BackgroundColor"
    )
    val textColor by animateColorAsState(
        if (isSelected) Color.White else Color.Black,
        label = "TextColor"
    )
    val fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50)) // Pill shape
            .clickable(onClick = onClick),
        color = backgroundColor,
        shadowElevation = if (isSelected) 3.dp else 1.dp
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = textColor,
                fontWeight = fontWeight,
                fontSize = 15.sp
            )
        }
    }
}

