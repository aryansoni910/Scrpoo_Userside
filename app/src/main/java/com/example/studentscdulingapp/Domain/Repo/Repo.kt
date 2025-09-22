package com.example.studentscdulingapp.Domain.Repo

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.example.studentscdulingapp.Common.ResultState
import com.example.studentscdulingapp.Domain.Model.GarbageScheduleParent
import com.example.studentscdulingapp.Domain.Model.Prediction
import com.example.studentscdulingapp.Domain.Model.RecycleSchduleParent
import com.example.studentscdulingapp.Domain.Model.ScheduleParent
import com.example.studentscdulingapp.Domain.Model.UserData
import com.example.studentscdulingapp.Domain.Model.UserDetailParent
import com.example.studentscdulingapp.data.DataBase.RewardManager
import kotlinx.coroutines.flow.Flow
import org.tensorflow.lite.task.vision.detector.Detection
import java.nio.MappedByteBuffer

interface Repo {
    fun login(userData: UserData): Flow<ResultState<String>>
    fun signup(userData: UserData): Flow<ResultState<String>>
    fun getschedule(scheduleParent: ScheduleParent): Flow<ResultState<UserData>>
    fun getUser(uid: String): Flow<ResultState<UserDetailParent>>
    fun recycleschedule(recycleSchduleParent: RecycleSchduleParent): Flow<ResultState<UserData>>
    fun garabageschedule(
        garbageScheduleParent: GarbageScheduleParent,
        imageUri: Uri,
        context: Context
    ): Flow<ResultState<UserData>>

    fun getRecycleSchedule(email: String): Flow<ResultState<List<RecycleSchduleParent>>>
    fun showAllData(): Flow<ResultState<List<UserDetailParent>>>
    suspend fun upsert(rewardManager: RewardManager)
    fun getAllReward(): Flow<List<RewardManager>>
    suspend fun delete(rewardManager: RewardManager)

    //     fun detect(bitmap: Bitmap): List<DetectionResult>
//     fun calculateRewardPoints(detections: List<DetectionResult>): Int}
    fun runModel(bitmap: Bitmap): Prediction
    fun loadModelFile(modelName: String): MappedByteBuffer
    fun preprocessImage(bitmap: Bitmap): Array<Array<Array<FloatArray>>>
}