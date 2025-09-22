package com.example.studentscdulingapp.presentation.Screen


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.studentscdulingapp.presentation.Navigation.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutAppScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "About App",
                        fontWeight = FontWeight.Bold, fontSize = 30.sp
                    )
                }},

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = _root_ide_package_.androidx.compose.ui.graphics.Color(
                        0xFF056208
                    ),
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)    .verticalScroll(rememberScrollState())
                ,
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .background(Color.White, shape = RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Welcome to Garbage & Recycling Order App!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = Color(0xFF056208)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "This app is designed to simplify and organize garbage and recycling management for homes, offices, and communities. With our app, you can easily schedule garbage pickups, request recycling collection, and manage scrap orders efficiently.\n\n" +
                                "Key features include:\n" +
                                "• Schedule garbage and recycling pickups at your convenience.\n" +
                                "• Upload photos and details of scrap items for collection.\n" +
                                "• Track the status of your orders in real-time.\n" +
                                "• Receive notifications and reminders for upcoming pickups.\n" +
                                "• Eco-friendly and efficient management of waste and recyclable materials.\n\n" +
                                "Our goal is to make waste disposal and recycling simple, organized, and environmentally responsible for everyone.",
                        fontSize = 16.sp,
                        textAlign = TextAlign.Start,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { navController.popBackStack() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF056208)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(0.5f)
                    ) {
                        Text(text = "OK", color = Color.White, fontSize = 18.sp)
                    }
                }
            }
        }

}
