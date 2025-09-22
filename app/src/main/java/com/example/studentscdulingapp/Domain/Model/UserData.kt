package com.example.studentscdulingapp.Domain.Model

import android.graphics.RectF

data class UserData (
    val name : String = "",
    val email : String = "",
    val phone : String = "",
    val password : String = "",
    val schedule: List<ScheduleTime> =listOf(),
    val description: List<Description> = emptyList(),
    val recycleSchedule: List<RecycleSchedule> = listOf(),
    val garbageSchedules: List<GarbageSchedule> = listOf(),
    val detail : List<Detail> = listOf(),

    )

data class Detail(
    val title : String = "",
    val file : String = ""
)

data class ScheduleTime(
    val subjectname: String ="",
    val starttime: String = "",
    val endtime : String =""
)

data class ScheduleParent(
    val nodeId : String= "",
    val schedule: ScheduleTime
)

data class Description(
    val image : String = "",
    val description : String = "",
)

data class UserDetailParent(
    val nodeId: String = "",
    val userData: UserData
)

data class Location(
    val latitude: Double,
    val longitude: Double
)

data class RecycleSchedule(
    val recycletype : String = "",
    val selectdate : String = "",
    val selecttime : String = "",
    val selectaddress : String= "",
    val approvestatus : String = ""
)

data class RecycleSchduleParent(
    val nodeId: String = "",

    val recycleSchduleParent: RecycleSchedule
)

data class RecycleType(
    val name: String,
    val description: String
)
data class GarbageSchedule(
    val date: String = "",
    val time: String = "",
    val address: String = "",
    val imageBase64: String = "",
    val approvestatus: String = "",
    val reward : Int = 0
)
data class GarbageScheduleParent(
    val nodeId: String = "",
    val garbageSchedule: GarbageSchedule

)
data class Prediction(
    val className: String = "",
    val confidence: Float = 0f
)


