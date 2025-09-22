package com.example.studentscdulingapp.Domain.UseCase

import com.example.studentscdulingapp.Domain.Repo.Repo
import com.example.studentscdulingapp.data.DataBase.RewardManager
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRewardUseCase @Inject constructor(private val repo: Repo) {
    fun getreward(): Flow<List<RewardManager>>{
        return repo.getAllReward()
    }
}