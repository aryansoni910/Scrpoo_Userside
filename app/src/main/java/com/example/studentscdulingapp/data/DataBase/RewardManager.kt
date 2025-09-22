package com.example.studentscdulingapp.data.DataBase

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rewardmanager")
data class RewardManager(
    @PrimaryKey(autoGenerate = true) var id: Int =0,
    var reward : String
)