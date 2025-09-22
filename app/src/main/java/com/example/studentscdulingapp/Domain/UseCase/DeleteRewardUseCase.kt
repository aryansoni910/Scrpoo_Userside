package com.example.studentscdulingapp.Domain.UseCase

import com.example.studentscdulingapp.Domain.Repo.Repo
import com.example.studentscdulingapp.data.DataBase.RewardManager
import javax.inject.Inject

class DeleteRewardUseCase @Inject constructor(private val repo: Repo) {
   suspend fun deleteReward(rewardManager: RewardManager){
       return repo.delete(rewardManager)
    }
}