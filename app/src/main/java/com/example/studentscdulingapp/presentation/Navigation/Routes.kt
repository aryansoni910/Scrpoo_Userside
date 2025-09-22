package com.example.studentscdulingapp.presentation.Navigation

import kotlinx.serialization.Serializable

sealed class Routes {
    @Serializable
    object LoginScreen

    @Serializable
    object SignUpScreen

    @Serializable
    object HomeScreen

    @Serializable
    object AddScheduleScreen

    @Serializable
    object GetUserdata

    @Serializable
    object Detailed

    @Serializable
    object AboutApp

    @Serializable
    object Term

    @Serializable
    object GarbageReward

    @Serializable
    object Profile

    @Serializable
    object InstantReward

    @Serializable
    object CameraScreen


}