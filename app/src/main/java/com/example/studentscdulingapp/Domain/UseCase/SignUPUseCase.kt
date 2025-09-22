package com.example.studentscdulingapp.Domain.UseCase

import com.example.studentscdulingapp.Common.ResultState
import com.example.studentscdulingapp.Domain.Model.UserData
import com.example.studentscdulingapp.Domain.Repo.Repo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SignUPUseCase @Inject constructor(private val repo: Repo) {
    fun signUpUser(userData: UserData):Flow<ResultState<String>>{
        return repo.signup(userData)
    }
}