package com.example.studentscdulingapp.data.RepoImpl

import android.app.Application
import android.content.Context
import android.content.res.AssetFileDescriptor
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.RectF
import android.net.Uri
import android.util.Log
import com.example.studentscdulingapp.Common.ResultState
import com.example.studentscdulingapp.Common.User_Collection
import com.example.studentscdulingapp.Domain.Model.GarbageScheduleParent
import com.example.studentscdulingapp.Domain.Model.RecycleSchduleParent
import com.example.studentscdulingapp.Domain.Model.ScheduleParent
import com.example.studentscdulingapp.Domain.Model.UserData
import com.example.studentscdulingapp.Domain.Model.UserDetailParent
import com.example.studentscdulingapp.Domain.Repo.Repo
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.io.ByteArrayOutputStream
import java.util.Date
import javax.inject.Inject
import android.util.Base64
import com.example.studentscdulingapp.Domain.Model.Prediction
import com.example.studentscdulingapp.data.DataBase.RewardManager
import com.example.studentscdulingapp.data.DataBase.RewardManagerDataBase

import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.common.ops.NormalizeOp
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import org.tensorflow.lite.task.core.BaseOptions
import org.tensorflow.lite.task.vision.detector.ObjectDetector
import org.tensorflow.lite.task.vision.detector.ObjectDetector.ObjectDetectorOptions
import java.io.FileInputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class RepoIMpl @Inject constructor(
    var firebaseAuth: FirebaseAuth,
    var firebaseFirestore: FirebaseFirestore,
    var rewardManagerDataBase: RewardManagerDataBase,
    @ApplicationContext private val context: Context
    ,private val app: Application) : Repo {


    override fun login(userData: UserData): Flow<ResultState<String>> = callbackFlow {
        trySend(ResultState.Loading)



        firebaseAuth.signInWithEmailAndPassword(userData.email, userData.password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    trySend(ResultState.Success("User Logged In Successfully"))
                } else {
                    if (it.exception != null) {
                        trySend(ResultState.Error(it.exception?.localizedMessage.toString()))
                    }
                }
            }



        awaitClose {
            close()
        }
    }

    override fun signup(userData: UserData): Flow<ResultState<String>> = callbackFlow {
        trySend(ResultState.Loading)

        firebaseAuth.createUserWithEmailAndPassword(userData.email, userData.password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    firebaseFirestore.collection(User_Collection)
                        .document(it.result?.user?.uid.toString()).set(userData)
                        .addOnCompleteListener {
                            if (it.isSuccessful) {
                                trySend(ResultState.Success("User Registered Successfully"))

                            } else {
                                if (it.exception != null) {
                                    trySend(ResultState.Error(it.exception?.localizedMessage.toString()))
                                }
                            }
                        }

                } else {
                    if (it.exception != null) {
                        trySend(ResultState.Error(it.exception?.localizedMessage.toString()))
                    }
                }

            }
        awaitClose {
            close()
        }

    }

    override fun getschedule(scheduleParent: ScheduleParent): Flow<ResultState<UserData>> =
        callbackFlow {
            trySend(ResultState.Loading)

            val userDocRef = firebaseFirestore.collection(User_Collection)
                .document(scheduleParent.nodeId)

            val expireAt =
                Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000) // 24 hours from now

            userDocRef.get().addOnSuccessListener { document ->
                if (document.exists()) {
                    // ✅ Update if exists
                    userDocRef.update("schedule", FieldValue.arrayUnion(scheduleParent.schedule))
                        .addOnSuccessListener {
                            trySend(ResultState.Success(UserData(/* updated info */)))
                            Log.d("schedule_debug", "Schedule updated successfully.")
                        }
                        .addOnFailureListener { e ->
                            trySend(ResultState.Error(e.localizedMessage ?: "Update failed"))
                        }
                } else {
                    // 🆕 Create document with TTL field
                    val newUser = hashMapOf(
                        "email" to scheduleParent.nodeId,
                        "schedule" to listOf(scheduleParent.schedule),
                        "expireAt" to expireAt // ⏳ TTL field
                    )
                    userDocRef.set(newUser)
                        .addOnSuccessListener {
                            trySend(ResultState.Success(UserData(/* initial data */)))
                            Log.d("schedule_debug", "New user document created with TTL.")
                        }
                        .addOnFailureListener { e ->
                            trySend(
                                ResultState.Error(
                                    e.localizedMessage ?: "Failed to create user doc"
                                )
                            )
                        }
                }
            }.addOnFailureListener { e ->
                trySend(ResultState.Error(e.localizedMessage ?: "Error fetching user document"))
            }

            awaitClose { close() }
        }

    override fun getUser(uid: String): Flow<ResultState<UserDetailParent>> = callbackFlow {
        trySend(ResultState.Loading)
        firebaseFirestore.collection(User_Collection).document(uid).get().addOnCompleteListener {
            if (it.isSuccessful) {
                val data = it.result.toObject(UserData::class.java)!!
                val startupUserParent = UserDetailParent(it.result.id, data)
                trySend(ResultState.Success(startupUserParent))
            } else {
                if (it.exception != null) {
                    trySend(ResultState.Error(it.exception?.localizedMessage.toString()))
                }
            }
        }
        awaitClose {
            close()
        }
    }

    override fun recycleschedule(recycleSchduleParent: RecycleSchduleParent): Flow<ResultState<UserData>> =
        callbackFlow {
            trySend(ResultState.Loading)

            val userDocRef = firebaseFirestore.collection(User_Collection)
                .document(recycleSchduleParent.nodeId)

            // 24 hours from now

            userDocRef.get().addOnSuccessListener { document ->
                if (document.exists()) {
                    // ✅ Update if exists
                    userDocRef.update(
                        "recycleSchedule",
                        FieldValue.arrayUnion(recycleSchduleParent.recycleSchduleParent)
                    )
                        .addOnSuccessListener {
                            trySend(ResultState.Success(UserData(/* updated info */)))
                            Log.d("schedule_debug", "Schedule updated successfully.")
                        }
                        .addOnFailureListener { e ->
                            trySend(ResultState.Error(e.localizedMessage ?: "Update failed"))
                        }
                } else {
                    // 🆕 Create document with TTL field
                    val newUser = hashMapOf(
                        "email" to recycleSchduleParent.nodeId,
                        "schedule" to listOf(recycleSchduleParent.recycleSchduleParent),
                    )
                    userDocRef.set(newUser)
                        .addOnSuccessListener {
                            trySend(ResultState.Success(UserData(/* initial data */)))
                            Log.d("schedule_debug", "New user document created with TTL.")
                        }
                        .addOnFailureListener { e ->
                            trySend(
                                ResultState.Error(
                                    e.localizedMessage ?: "Failed to create user doc"
                                )
                            )
                        }
                }
            }.addOnFailureListener { e ->
                trySend(ResultState.Error(e.localizedMessage ?: "Error fetching user document"))
            }

            awaitClose { close() }
        }

    override fun garabageschedule(
        garbageScheduleParent: GarbageScheduleParent,
        imageUri: Uri,
        context: Context
    ): Flow<ResultState<UserData>> = callbackFlow {
        trySend(ResultState.Loading)

        try {
            val inputStream = context.contentResolver.openInputStream(imageUri)
            val bitmap = BitmapFactory.decodeStream(inputStream)

            val outputStream = ByteArrayOutputStream()

            // ✅ Resize to smaller dimension (200x200) + compress JPEG quality (30%)
            val resizedBitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true)
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 30, outputStream)

            val byteArray = outputStream.toByteArray()
            val base64Image = Base64.encodeToString(byteArray, Base64.NO_WRAP)

            val updatedSchedule =
                garbageScheduleParent.garbageSchedule.copy(imageBase64 = base64Image)

            val userDocRef = firebaseFirestore.collection("user")
                .document(garbageScheduleParent.nodeId)

            userDocRef.get().addOnSuccessListener { document ->
                if (document.exists()) {
                    userDocRef.update("garbageSchedules", FieldValue.arrayUnion(updatedSchedule))
                        .addOnSuccessListener {
                            trySend(ResultState.Success(UserData()))
                            Log.d(
                                "schedule_debug",
                                "Garbage schedule updated with resized base64 image."
                            )
                        }
                        .addOnFailureListener { e ->
                            trySend(
                                ResultState.Error(
                                    e.localizedMessage ?: "Failed to update schedule"
                                )
                            )
                        }
                } else {
                    val newUser = hashMapOf(
                        "email" to garbageScheduleParent.nodeId,
                        "garbageSchedules" to listOf(updatedSchedule)
                    )
                    userDocRef.set(newUser)
                        .addOnSuccessListener {
                            trySend(ResultState.Success(UserData()))
                            Log.d(
                                "schedule_debug",
                                "New user created with garbage schedule & resized image."
                            )
                        }
                        .addOnFailureListener { e ->
                            trySend(
                                ResultState.Error(
                                    e.localizedMessage ?: "Failed to create user doc"
                                )
                            )
                        }
                }
            }.addOnFailureListener { e ->
                trySend(ResultState.Error(e.localizedMessage ?: "Error fetching user document"))
            }
        } catch (e: Exception) {
            trySend(ResultState.Error("Failed to encode image: ${e.localizedMessage}"))
        }

        awaitClose { close() }
    }


    private val Admin_Collection = "Admin"

    override fun getRecycleSchedule(email: String): Flow<ResultState<List<RecycleSchduleParent>>> =
        callbackFlow {
            trySend(ResultState.Loading)

            val userDocRef = firebaseFirestore.collection(User_Collection).document(email)

            userDocRef.get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null && snapshot.exists()) {
                        val schedules =
                            snapshot.toObject(UserData::class.java)?.recycleSchedule ?: emptyList()
                        trySend(ResultState.Success(emptyList()))
                    } else {
                        trySend(ResultState.Success(emptyList()))
                    }
                }
                .addOnFailureListener { e ->
                    trySend(ResultState.Error(e.localizedMessage ?: "Error fetching schedules"))
                }

            awaitClose { close() }
        }

    override fun showAllData(): Flow<ResultState<List<UserDetailParent>>> = callbackFlow {
        trySend(ResultState.Loading)

        firebaseFirestore.collection(Admin_Collection).get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userList = task.result?.map { document ->
                        val userData = document.toObject(UserData::class.java)
                        UserDetailParent(
                            nodeId = document.id,   // ✅ Firestore doc ID
                            userData = userData     // ✅ mapped user data
                        )
                    } ?: emptyList()

                    trySend(ResultState.Success(userList))
                } else {
                    val errorMsg = task.exception?.localizedMessage ?: "Unknown error"
                    trySend(ResultState.Error(errorMsg))
                }
            }

        awaitClose { close() }
    }




        private val tflite: Interpreter
        private val classes = arrayOf(
            "cigarette_butt", "plastic_bottle", "can",
            "paper", "glass", "organic", "other"
        )

        init {
            tflite = Interpreter(loadModelFile("scrpoo_mlkit.tflite"))
        }

        override fun loadModelFile(modelName: String): MappedByteBuffer {
            val fileDescriptor: AssetFileDescriptor = app.assets.openFd(modelName)
            val inputStream = fileDescriptor.createInputStream()
            val fileChannel = inputStream.channel
            return fileChannel.map(FileChannel.MapMode.READ_ONLY, fileDescriptor.startOffset, fileDescriptor.declaredLength)
        }

        override fun preprocessImage(bitmap: Bitmap): Array<Array<Array<FloatArray>>> {
            val resized = Bitmap.createScaledBitmap(bitmap, 416, 416, true)
            val input = Array(1) { Array(416) { Array(416) { FloatArray(3) } } }

            for (y in 0 until 416) {
                for (x in 0 until 416) {
                    val pixel = resized.getPixel(x, y)
                    input[0][y][x][0] = ((pixel shr 16 and 0xFF) / 255.0f)
                    input[0][y][x][1] = ((pixel shr 8 and 0xFF) / 255.0f)
                    input[0][y][x][2] = ((pixel and 0xFF) / 255.0f)
                }
            }
            return input
        }

        override fun runModel(bitmap: Bitmap): Prediction {
            val input = preprocessImage(bitmap)
            val output = Array(1) { FloatArray(classes.size) }
            tflite.run(input, output)

            val maxIndex = output[0].indices.maxByOrNull { output[0][it] } ?: -1
            val confidence = if (maxIndex != -1) output[0][maxIndex] else 0f
            val className = if (maxIndex != -1) classes[maxIndex] else "Unknown"

            Log.d("TFLiteOutput", "Predicted: $className, Confidence: $confidence")
            return Prediction(className, confidence)
        }


    override suspend fun upsert(rewardManager: RewardManager) =
        rewardManagerDataBase.dao().upsertPassword(rewardManager)

    override fun getAllReward(): Flow<List<RewardManager>> =
        rewardManagerDataBase.dao().getPassword().onEach { rewards ->
        }

    override suspend fun delete(rewardManager: RewardManager) =
        rewardManagerDataBase.dao().deletePassword(rewardManager)

}
