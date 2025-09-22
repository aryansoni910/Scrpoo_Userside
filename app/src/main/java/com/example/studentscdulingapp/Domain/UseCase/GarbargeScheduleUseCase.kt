package com.example.studentscdulingapp.Domain.UseCase

import android.content.Context
import android.media.Image
import android.net.Uri
import com.example.studentscdulingapp.Common.ResultState
import com.example.studentscdulingapp.Domain.Model.GarbageScheduleParent
import com.example.studentscdulingapp.Domain.Model.UserData
import com.example.studentscdulingapp.Domain.Repo.Repo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GarbargeScheduleUseCase @Inject constructor(private val repo: Repo){
    fun garbageSchdule(garbageScheduleParent: GarbageScheduleParent, imageUri: Uri, context: Context): Flow<ResultState<UserData>>{
        return repo.garabageschedule(garbageScheduleParent,imageUri,context)
    }
}