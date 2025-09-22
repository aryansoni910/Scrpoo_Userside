package com.example.studentscdulingapp.Common

import com.example.studentscdulingapp.Domain.Model.Location


sealed class ResultState<out T> {
    data class Success<out T>(val data: T) : ResultState<T>()
    data class Error<T> (val message : String):ResultState<T>()

    data  object  Loading : ResultState<Nothing>()

}

sealed class LocationResult {
    data class Success(val location: Location) : LocationResult()
    data class Error(val message: String) : LocationResult()
}