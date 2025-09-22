package com.example.studentscdulingapp.Domain.UseCase

import com.example.studentscdulingapp.Common.ResultState
import com.example.studentscdulingapp.Domain.Model.RecycleSchduleParent
import com.example.studentscdulingapp.Domain.Model.ScheduleParent
import com.example.studentscdulingapp.Domain.Model.UserData
import com.example.studentscdulingapp.Domain.Repo.Repo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RecycleSchduleUseCase@Inject constructor(private val repo: Repo) {
    fun recyclescehdule(recycleSchduleParent: RecycleSchduleParent): Flow<ResultState<UserData>>{
        return repo.recycleschedule(recycleSchduleParent)
    }
}