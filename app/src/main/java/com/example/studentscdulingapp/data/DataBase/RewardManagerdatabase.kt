package com.example.studentscdulingapp.data.DataBase

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [RewardManager::class], version = 3, exportSchema = true)
abstract class RewardManagerDataBase : RoomDatabase(){
    abstract fun dao() : Dao
}