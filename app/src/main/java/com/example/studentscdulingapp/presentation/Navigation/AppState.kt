package com.example.studentscdulingapp.presentation.Navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.studentscdulingapp.presentation.Navigation.Routes
import com.example.studentscdulingapp.presentation.Screen.AboutAppScreen
import com.example.studentscdulingapp.presentation.Screen.AddScheduleScreen
import com.example.studentscdulingapp.presentation.Screen.CameraScreen
import com.example.studentscdulingapp.presentation.Screen.DetailScreen
import com.example.studentscdulingapp.presentation.Screen.HomeScreen
import com.example.studentscdulingapp.presentation.Screen.InstantRewardsScreen
import com.example.studentscdulingapp.presentation.Screen.LoginScreen
import com.example.studentscdulingapp.presentation.Screen.ProfileScreen
import com.example.studentscdulingapp.presentation.Screen.RewardsScreen
import com.example.studentscdulingapp.presentation.Screen.SignUpScreen
import com.example.studentscdulingapp.presentation.Screen.TermsPrivacyScreen
import com.google.firebase.auth.FirebaseAuth

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun AppState() {
    val navController = rememberNavController()

    // FirebaseAuth instance
    val firebaseAuth = FirebaseAuth.getInstance()
    val startDestination =
        if (firebaseAuth.currentUser != null) Routes.HomeScreen else Routes.LoginScreen

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable<Routes.LoginScreen> {
            LoginScreen(navController = navController)
        }
        composable<Routes.SignUpScreen> {
            SignUpScreen(navController = navController)
        }
        composable<Routes.HomeScreen> {
            HomeScreen(navController)
        }
        composable<Routes.AddScheduleScreen> {
            AddScheduleScreen(
                navController = navController,
                firebaseAuth = firebaseAuth
            )
        }
        composable<Routes.GetUserdata> {
            ProfileScreen(
                navController = navController,
                firebaseAuth = firebaseAuth
            )
        }
        composable<Routes.Detailed> {
            DetailScreen(navController = navController)
        }
        composable<Routes.AboutApp> {
            AboutAppScreen(navController)
        }
        composable<Routes.Term> {
            TermsPrivacyScreen(navController, title = "")
        }
        composable<Routes.GarbageReward> {
            RewardsScreen(
                firebaseAuth = firebaseAuth,
                navController = navController
            )

        }
        composable < Routes.Profile>{
            ProfileScreen(  firebaseAuth = firebaseAuth,
                navController = navController)
        }
        composable<Routes.InstantReward> {
            InstantRewardsScreen(navController = navController)
        }

        composable<Routes.CameraScreen> {
            CameraScreen(navController = navController)
        }
    }
}
