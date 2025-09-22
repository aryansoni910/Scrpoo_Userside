package com.example.studentscdulingapp.data.Di

import android.app.Application
import androidx.room.Room
import com.example.studentscdulingapp.data.DataBase.RewardManager
import com.example.studentscdulingapp.data.DataBase.RewardManagerDataBase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Singleton
    @Provides
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Singleton
    @Provides
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Singleton
    @Provides
    fun provideDataBase(application: Application): RewardManagerDataBase {
        return Room.databaseBuilder(
            application.applicationContext,
            RewardManagerDataBase::class.java,
             "reward_manager"
        ).fallbackToDestructiveMigration().build()
    }
}