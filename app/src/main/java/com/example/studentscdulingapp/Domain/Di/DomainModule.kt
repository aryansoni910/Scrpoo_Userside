package com.example.studentscdulingapp.Domain.Di

import android.app.Application
import android.content.Context
import com.example.studentscdulingapp.Domain.Repo.Repo
import com.example.studentscdulingapp.data.DataBase.RewardManagerDataBase
import com.example.studentscdulingapp.data.RepoImpl.RepoIMpl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent


@Module
@InstallIn(SingletonComponent::class)

class DomainModule {


    @Provides
    fun provideRepo(firebaseAuth: FirebaseAuth,firebaseFirestore: FirebaseFirestore,rewardManagerDataBase: RewardManagerDataBase, @ApplicationContext context: Context,app : Application): Repo {
        return RepoIMpl(
            firebaseAuth,firebaseFirestore,rewardManagerDataBase, context,app
        )

    }
}