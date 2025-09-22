package com.example.studentscdulingapp.Domain.UseCase

import com.example.studentscdulingapp.Common.ResultState
import com.example.studentscdulingapp.Domain.Model.UserDetailParent
import com.example.studentscdulingapp.Domain.Repo.Repo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UserDataUseCase @Inject constructor(private val repo: Repo) {
    fun getuser(uid : String): Flow<ResultState<UserDetailParent>>{
        return  repo.getUser(uid)
    }
}