package com.example.studentscdulingapp.presentation.ViewModel

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentscdulingapp.Common.LocationResult
import com.example.studentscdulingapp.Common.ResultState
import com.example.studentscdulingapp.Domain.Model.GarbageScheduleParent
import com.example.studentscdulingapp.Domain.Model.Location
import com.example.studentscdulingapp.Domain.Model.Prediction
import com.example.studentscdulingapp.Domain.Model.RecycleSchduleParent
import com.example.studentscdulingapp.Domain.Model.ScheduleParent
import com.example.studentscdulingapp.Domain.Model.UserData
import com.example.studentscdulingapp.Domain.Model.UserDetailParent
import com.example.studentscdulingapp.Domain.Repo.Repo
import com.example.studentscdulingapp.Domain.UseCase.DeleteRewardUseCase
import com.example.studentscdulingapp.Domain.UseCase.GarbargeScheduleUseCase
import com.example.studentscdulingapp.Domain.UseCase.GetRewardUseCase
import com.example.studentscdulingapp.Domain.UseCase.GetscheduleUseCase
import com.example.studentscdulingapp.Domain.UseCase.LoginUseCase
import com.example.studentscdulingapp.Domain.UseCase.RecycleSchduleUseCase
import com.example.studentscdulingapp.Domain.UseCase.ShowAlldataUseCase
import com.example.studentscdulingapp.Domain.UseCase.SignUPUseCase
import com.example.studentscdulingapp.Domain.UseCase.UpsertRewardUseCase
import com.example.studentscdulingapp.Domain.UseCase.UserDataUseCase
import com.example.studentscdulingapp.data.DataBase.RewardManager
import com.example.studentscdulingapp.data.RepoImpl.RepoIMpl
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import javax.inject.Inject
import kotlin.coroutines.resume


@HiltViewModel
class ProjectViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val signUPUseCase: SignUPUseCase,
    private val getscheduleUseCase: GetscheduleUseCase,
    private val userDataUseCase: UserDataUseCase,
    private val recycleSchduleUseCase: RecycleSchduleUseCase,
    private val garbargeScheduleUseCase: GarbargeScheduleUseCase,
    private val showAlldataUseCase: ShowAlldataUseCase,
    private val deleteRewardUseCase: DeleteRewardUseCase,
    private val getRewardUseCase: GetRewardUseCase,
    private val upsertRewardUseCase: UpsertRewardUseCase,
    private val repo: Repo,application: Application
) : ViewModel() {

    private val _showalldataState = MutableStateFlow(ShowAlldataState())
    val showalldataState = _showalldataState.asStateFlow()

    private val _garbageScheduleState = MutableStateFlow(GarbageScheduleState())
    val garbageScheduleState = _garbageScheduleState.asStateFlow()

    private val _loginScreenState = MutableStateFlow(LoginScreenState())
    val loginScreenState = _loginScreenState.asStateFlow()

    private val _SignUpState = MutableStateFlow(SignUpScreenState())
    val SignUpState = _SignUpState.asStateFlow()

    private val _getscheduleState = MutableStateFlow(GetScheduleState())
    val getschedulestate = _getscheduleState.asStateFlow()

    private val _getuserdatastate = MutableStateFlow(GetUserDataState())
    val getuserdatastate = _getuserdatastate.asStateFlow()

    private val _recycleScheduleState = MutableStateFlow(RecycleScheduleState())
    val recycleschedulestate = _recycleScheduleState.asStateFlow()

    private var _rewardstate = MutableStateFlow(AppState())
    val allreward = getRewardUseCase.getreward().stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(),
        initialValue = emptyList()
    )
    var rewardstate = combine( _rewardstate,allreward){
            _rewardstate,reward->
        _rewardstate.copy(allreward = reward)
    }.stateIn(
        scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppState()
    )
    fun getallreward() {
        viewModelScope.launch {
            getRewardUseCase.getreward().collect {
                _rewardstate.value = _rewardstate.value.copy(allreward = it)
            }
        }
    }

    private val _prediction = MutableStateFlow(Prediction())
    val prediction: StateFlow<Prediction> = _prediction

    fun predictFromBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            val result = repo.runModel(bitmap)
            _prediction.value = result
        }
    }



        fun upsertreward(points: Int? = null) {
            // Use the points value if provided, otherwise default to 0
            val newReward = RewardManager(
                id = 0,
                reward = points?.toString() ?: "0"  // store points as string
            )

            Log.d("RewardDebug", "ViewModel upsertreward called with: ${newReward.reward}")

            viewModelScope.launch {
                try {
                    upsertRewardUseCase.upserreward(newReward)
                    Log.d("RewardDebug", "Use case completed successfully")

                    // Refresh the rewards list after saving
                    getallreward()
                } catch (e: Exception) {
                    Log.e("RewardDebug", "Error in upsertreward", e)
                }
            }

            // Clear state if no points passed
            if (points == null) {
                rewardstate.value.id.value = 0
                rewardstate.value.reward.value = ""
            }




    }

    fun deletereward(){
        val reward = RewardManager(
            id = rewardstate.value.id.value,
            reward = rewardstate.value.reward.value
        )
        viewModelScope.launch {
            deleteRewardUseCase.deleteReward(reward)
        }
        rewardstate.value.id.value =0
        rewardstate.value.reward.value =""

    }



    fun SignUp(userData: UserData) {
        viewModelScope.launch {
            signUPUseCase.signUpUser(userData).collect {
                when (it) {
                    is ResultState.Error -> {
                        _SignUpState.value = SignUpScreenState(error = it.message)
                    }

                    ResultState.Loading -> {
                        _SignUpState.value = SignUpScreenState(isLoading = true)
                    }

                    is ResultState.Success -> {
                        _SignUpState.value = SignUpScreenState(userData = it.data)
                    }
                }
            }

        }
    }

    fun login(userData: UserData) {
        viewModelScope.launch {
            loginUseCase.loginuser(userData).collect {
                when (it) {
                    is ResultState.Error -> {
                        _loginScreenState.value = LoginScreenState(error = it.message)
                    }

                    ResultState.Loading -> {
                        _loginScreenState.value = LoginScreenState(isLoading = true)
                    }

                    is ResultState.Success -> {
                        _loginScreenState.value = LoginScreenState(userData = it.data)
                    }
                }
            }
        }
    }
    fun clearRecycleScheduleData() {
        _recycleScheduleState.value = _recycleScheduleState.value.copy(
            recyclescheduledata = "",
            error = null,
            isLoading = false
        )
    }

    fun getscheduled(scheduleParent: ScheduleParent) {
        viewModelScope.launch {
            getscheduleUseCase.getscehdule(scheduleParent).collect {
                when (it) {
                    is ResultState.Error -> {
                        _getscheduleState.value = GetScheduleState(error = it.message)
                    }

                    ResultState.Loading -> {
                        _getscheduleState.value = GetScheduleState(isLoading = true)
                    }

                    is ResultState.Success<*> -> {
                        _getscheduleState.value =
                            GetScheduleState(getscheduledata = it.data.toString())
                    }
                }
            }
        }
    }
    fun submitGarbageSchedule(garbageScheduleParent: GarbageScheduleParent, imageUri: Uri, context: Context) {
        viewModelScope.launch {
            garbargeScheduleUseCase.garbageSchdule(garbageScheduleParent, imageUri, context).collect {
                when (it) {
                    is ResultState.Error -> {
                        _garbageScheduleState.value = GarbageScheduleState(error = it.message)
                    }
                    ResultState.Loading -> {
                        _garbageScheduleState.value = GarbageScheduleState(isLoading = true)
                    }
                    is ResultState.Success<*> -> {
                        _garbageScheduleState.value = GarbageScheduleState(data = it.data.toString())
                    }
                }
            }
        }
    }


    fun recycleschedule(recycleSchduleParent: RecycleSchduleParent) {
        viewModelScope.launch {
            recycleSchduleUseCase.recyclescehdule(recycleSchduleParent).collect {
                when (it) {
                    is ResultState.Error -> {
                        _recycleScheduleState.value = RecycleScheduleState(error = it.message)
                    }

                    ResultState.Loading -> {
                        _recycleScheduleState.value = RecycleScheduleState(isLoading = true)
                    }

                    is ResultState.Success<*> -> {
                        _recycleScheduleState.value =
                            RecycleScheduleState(recyclescheduledata = it.data.toString())
                    }
                }
            }
        }
    }

    fun getUser(uid: String) {
        viewModelScope.launch {
            userDataUseCase.getuser(uid).collect {
                when (it) {
                    is ResultState.Error -> {
                        _getuserdatastate.value = GetUserDataState(isError = it.message)
                    }

                    ResultState.Loading -> {
                        _getuserdatastate.value = GetUserDataState(isLoading = true)
                    }

                    is ResultState.Success -> {
                        _getuserdatastate.value = GetUserDataState(userData = it.data)
                    }
                }
            }
        }
    }

    fun showalldata(){
        viewModelScope.launch {
            showAlldataUseCase.showallData().collect {
                when (it){
                    is ResultState.Loading -> {
                        _showalldataState.value = ShowAlldataState(isLoading = true)
                    }
                    is ResultState.Success -> {
                        _showalldataState.value = ShowAlldataState(data = it.data)
                    }
                    is ResultState.Error -> {
                        _showalldataState.value = ShowAlldataState(error = it.message)
                    }
                }
            }
        }
    }



}

data class LoginScreenState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val userData: String? = null
)

data class SignUpScreenState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val userData: String? = null
)

data class GetScheduleState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val getscheduledata: String? = null
)

data class GetUserDataState(
    val isLoading: Boolean = false,
    val isError: String? = null,
    val userData: UserDetailParent? = null
)
data class RecycleScheduleState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val recyclescheduledata: String? = null
)
data class GarbageScheduleState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val data: String? = null
)

data class ShowAlldataState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val data: List<UserDetailParent> = emptyList()
)


data class AppState(
    var allreward :List<RewardManager> = emptyList<RewardManager>(),
    var id:MutableState<Int> = mutableStateOf(0),
    var reward :MutableState<String> = mutableStateOf("")
)



class LocationHelper(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val geocoder = Geocoder(context, Locale.getDefault())

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): LocationResult {
        return suspendCancellableCoroutine { continuation ->
            try {
                val cancellationTokenSource = CancellationTokenSource()

                // Set up cancellation
                continuation.invokeOnCancellation {
                    cancellationTokenSource.cancel()
                }

                val locationRequest = CurrentLocationRequest.Builder()
                    .setDurationMillis(10000) // 10 seconds timeout
                    .setMaxUpdateAgeMillis(60000) // Accept locations up to 1 minute old
                    .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                    .build()

                fusedLocationClient.getCurrentLocation(
                    locationRequest,
                    cancellationTokenSource.token
                ).addOnSuccessListener { location ->
                    if (location != null) {
                        continuation.resume(
                            LocationResult.Success(
                                Location(location.latitude, location.longitude)
                            )
                        )
                    } else {
                        continuation.resume(
                            LocationResult.Error("Unable to get current location")
                        )
                    }
                }.addOnFailureListener { exception ->
                    continuation.resume(
                        LocationResult.Error(exception.message ?: "Location request failed")
                    )
                }

            } catch (e: SecurityException) {
                continuation.resume(
                    LocationResult.Error("Location permission not granted")
                )
            } catch (e: Exception) {
                continuation.resume(
                    LocationResult.Error(e.message ?: "Unknown error occurred")
                )
            }
        }
    }

    suspend fun getAddressFromLocation(location: Location): String {
        return suspendCancellableCoroutine { continuation ->
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    // For Android 13+ (API 33+)
                    geocoder.getFromLocation(
                        location.latitude,
                        location.longitude,
                        1
                    ) { addresses ->
                        if (addresses.isNotEmpty()) {
                            val address = addresses[0]
                            val fullAddress = buildString {
                                address.getAddressLine(0)?.let { append(it) }
                            }
                            continuation.resume(fullAddress.ifEmpty { "Address not found" })
                        } else {
                            continuation.resume("Address not found")
                        }
                    }
                } else {
                    // For older Android versions
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(
                        location.latitude,
                        location.longitude,
                        1
                    )

                    if (!addresses.isNullOrEmpty()) {
                        val address = addresses[0]
                        val fullAddress = address.getAddressLine(0) ?: "Address not found"
                        continuation.resume(fullAddress)
                    } else {
                        continuation.resume("Address not found")
                    }
                }
            } catch (e: Exception) {
                continuation.resume("Unable to get address: ${e.message}")
            }
        }
    }
}