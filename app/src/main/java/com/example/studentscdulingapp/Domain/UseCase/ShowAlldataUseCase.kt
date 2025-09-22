package com.example.studentscdulingapp.Domain.UseCase

import com.example.studentscdulingapp.Common.ResultState
import com.example.studentscdulingapp.Domain.Model.UserData
import com.example.studentscdulingapp.Domain.Model.UserDetailParent
import com.example.studentscdulingapp.Domain.Repo.Repo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ShowAlldataUseCase @Inject constructor(private val repo: Repo) {
    fun showallData(): Flow<ResultState<List<UserDetailParent>>> {
        return repo.showAllData()
    }
}