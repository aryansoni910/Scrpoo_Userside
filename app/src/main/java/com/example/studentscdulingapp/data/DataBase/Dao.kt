package com.example.studentscdulingapp.data.DataBase

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface Dao {
    @Upsert
    suspend fun upsertPassword(rewardManager: RewardManager)

    @Delete
    suspend fun deletePassword(rewardManager: RewardManager)

    @Query("SELECT * FROM rewardmanager")
    fun getPassword(): Flow<List<RewardManager>>


}