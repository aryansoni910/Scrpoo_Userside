package com.example.studentscdulingapp.Domain.UseCase

import androidx.room.Insert
import com.example.studentscdulingapp.Domain.Repo.Repo
import com.example.studentscdulingapp.data.DataBase.RewardManager
import javax.inject.Inject

class UpsertRewardUseCase @Inject constructor(private val repo: Repo) {
    suspend fun upserreward(rewardManager: RewardManager){
        return repo.upsert(rewardManager)
    }

}