package com.example.studentscdulingapp.presentation.Screen

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.SettingsApplications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.studentscdulingapp.R
import com.example.studentscdulingapp.presentation.Navigation.Routes
import com.example.studentscdulingapp.presentation.Screen.ProfileScreen
import com.example.studentscdulingapp.presentation.Screen.SchduleScreen
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import okhttp3.Route

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    var selectedTab by remember { mutableStateOf(0) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val selectedItem = remember { mutableStateOf("") }
    val context = LocalContext.current
    val openAppSettings = {
        val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:" + context.packageName)
        }
        context.startActivity(intent)
    }


    val drawerItem = listOf(
        Screen("Garbage Reward", R.drawable.congratulation) {
            navController.navigate(Routes.GarbageReward)
        },
        Screen(
            "Instant Reward",
            R.drawable.coin
        ) { navController.navigate(Routes.InstantReward) },
        Screen(
            "Detailed",
            image = R.drawable.information
        ) { navController.navigate(Routes.Detailed) },
        Screen("Term and Condition", R.drawable.home) { navController.navigate(Routes.Term) },
        Screen(
            "About app",
            image = R.drawable.aboutapp
        ) { navController.navigate(Routes.AboutApp) },
        Screen("Settings", image = R.drawable.settings) { openAppSettings() }

    )
    var showExitDialog by remember { mutableStateOf(false) }

    // 🔹 BackHandler for HomeScreen
    BackHandler {
        showExitDialog = true
    }

    // 🔹 Exit Confirmation Dialog
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text("Exit App", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Do you really want to exit the app?")
            },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    // Close app
                    (context as? android.app.Activity)?.finishAffinity()
                }) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("No")
                }
            }
        )
    }


    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = Color.White
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Color(0xFF056208)

                        )
                        .fillMaxWidth()

                ) {
                    Text(
                        "Menu",
                        style = TextStyle(
                            fontSize = 35.sp,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            color = Color.Black
                        ),
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(30.dp))
                drawerItem.forEach { item ->
                    NavigationDrawerItem(
                        icon = {
                            Image(
                                painter = painterResource(id = item.image),
                                contentDescription = item.title,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = { Text(text = item.title, color = Color.Black) },
                        selected = item.title == selectedItem.value,
                        onClick = {
                            selectedItem.value = item.title
                            scope.launch { drawerState.close() }
                            item.onClick()  // Trigger navigation here


                            // Handle drawer click logic here
                            // You can update a new state if you want to show drawer-specific UI
                        },
                        modifier = Modifier
                            .padding(5.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = "Scrpoo",
                                color = Color.Black,
                                style = TextStyle(
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = FontStyle.Italic
                                ),
                            )
                        }
                    }, navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu",
                                modifier = Modifier.size(40.dp),
                                tint = Color.Black
                            )
                        }
                    }, actions = {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profile",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .size(40.dp)
                                .clickable {
                                    navController.navigate(
                                        Routes.Profile
                                    )
                                }
                        )
                    },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = Color(0xFF056208)
                    )
                )
            },
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(WindowInsets.systemBars.asPaddingValues())
                ) {
                    BottomNavigationBar(
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it }
                    )
                }
            },
            content = { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    when (selectedTab) {
                        0 -> DescriptionsScreen()
                        1 -> SchduleScreen()
                        2 -> CameraScreen(navController = navController)
                        3 -> RatesScreen()
                        4 -> OrdersScreen(firebaseAuth = FirebaseAuth.getInstance())

                    }
                }
            }
        )
    }
}

@Composable
fun BottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val icons = listOf(
        R.drawable.home,
        R.drawable.schdule,
        R.drawable.camera,
        R.drawable.dollar,
        R.drawable.order,
    )

    val labels = listOf(
        "Home",
        "Schedule",
        "Reward",
        "Rates",
        "Order",
    )

    BottomNavigation(
        modifier = Modifier.height(70.dp),
        backgroundColor = Color(0xFF056208),
        contentColor = Color.Black
    ) {
        icons.forEachIndexed { index, iconRes ->
            BottomNavigationItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(iconRes),
                            contentDescription = labels[index],
                            modifier = if (selectedTab == index) Modifier
                                .size(height = 35.dp, width = 35.dp)
                                .padding(top = 5.dp) else Modifier
                                .size(height = 25.dp, width = 25.dp)
                                .padding(top = 5.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = labels[index],
                            fontSize = 12.sp,
                            color = if (selectedTab == index) Color.White else Color.Black
                        )
                    }
                },
                selectedContentColor = Color.White,
                unselectedContentColor = Color.Black
            )
        }
    }
}


data class Screen(
    val title: String,
    val image: Int,
    val onClick: () -> Unit
)
