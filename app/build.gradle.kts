import org.gradle.kotlin.dsl.implementation

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)   // <-- Here
    alias(libs.plugins.kotlin.compose)   // <-- and this may also bring kotlin.android internally
    alias(libs.plugins.google.gms.google.services)
    id("com.google.dagger.hilt.android")
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.0"

    id("kotlin-kapt")
    id("com.google.devtools.ksp")
}


android {
    namespace = "com.example.studentscdulingapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.studentscdulingapp"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }


    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }



    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
        resources {
            // Correct syntax for Kotlin DSL
            // Prevent compressing .tflite files
            excludes += setOf("META-INF/*") // optional
            pickFirsts += setOf("*.tflite") // ensures model is included

        }
    }

}


    dependencies {
        // Core + Compose
        implementation(libs.androidx.core.ktx)
        implementation(libs.androidx.lifecycle.runtime.ktx)
        implementation(libs.androidx.activity.compose)
        implementation(platform(libs.androidx.compose.bom))
        implementation(libs.androidx.ui)
        implementation(libs.androidx.ui.graphics)
        implementation(libs.androidx.ui.tooling.preview)
        implementation(libs.androidx.material3)

        // Firebase
        implementation(libs.firebase.firestore)
        implementation(libs.firebase.auth)

        // Google Sign In / Auth / Location / Maps (choose latest versions)
        implementation ("com.google.android.gms:play-services-auth:21.3.0")
        implementation ("com.google.android.gms:play-services-location:21.3.0")
        implementation ("com.google.android.gms:play-services-maps:19.0.0")

        // Maps Compose (keep only one)
        implementation("com.google.maps.android:maps-compose:4.3.0")
        implementation ("com.google.maps.android:maps-utils-ktx:2.2.0")
        implementation("com.google.maps.android:android-maps-utils:3.10.0")

        // Accompanist Permissions
        implementation("com.google.accompanist:accompanist-permissions:0.33.2-alpha")

        // Coil
        implementation("io.coil-kt:coil-compose:2.4.0")

        // Material icons
        implementation ("androidx.compose.material:material-icons-extended:1.7.8")

        // Lottie
        implementation ("com.airbnb.android:lottie-compose:6.6.0")

        // Serialization
        implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")

        // Hilt
        implementation("com.google.dagger:hilt-android:2.51.1")
        implementation(libs.androidx.credentials)
        implementation(libs.androidx.credentials.play.services.auth)
        implementation(libs.googleid)
        kapt("com.google.dagger:hilt-android-compiler:2.51.1")
        implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

        // Navigation
        implementation("androidx.navigation:navigation-common:2.8.3")

        // Room (only KSP, remove annotationProcessor)
        val room_version = "2.6.1"
        implementation ("androidx.room:room-runtime:$room_version")
        implementation("androidx.room:room-ktx:$room_version")
        ksp("androidx.room:room-compiler:$room_version")

        // Splash screen
        implementation ("androidx.core:core-splashscreen:1.0.1")

        // CameraX (use latest stable across all artifacts)
        val camerax_version = "1.3.4"
        implementation ("androidx.camera:camera-core:$camerax_version")
        implementation ("androidx.camera:camera-camera2:$camerax_version")
        implementation ("androidx.camera:camera-lifecycle:$camerax_version")
        implementation ("androidx.camera:camera-view:$camerax_version")
        implementation ("androidx.camera:camera-extensions:$camerax_version")

        // Lifecycle Compose
        implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.2")

        // Guava for ListenableFuture
        implementation ("com.google.guava:guava:31.1-android")
        implementation("androidx.compose.material:material:1.7.8")
// Firebase BOM


// ML Kit for custom TFLite models

// Jetpack Compose
        implementation ("androidx.compose.ui:ui:1.6.0")
        implementation ("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.2")
        implementation ("androidx.activity:activity-compose:1.8.0")
// Firebase ML Kit
        implementation ("org.tensorflow:tensorflow-lite:2.15.0")
        implementation ("org.tensorflow:tensorflow-lite-support:0.4.3")
        // Testing


        implementation ("org.tensorflow:tensorflow-lite-task-vision:0.4.4")


        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
        testImplementation(libs.junit)
        androidTestImplementation(libs.androidx.junit)
        androidTestImplementation(libs.androidx.espresso.core)
        androidTestImplementation(platform(libs.androidx.compose.bom))
        androidTestImplementation(libs.androidx.ui.test.junit4)
        debugImplementation(libs.androidx.ui.tooling)
        debugImplementation(libs.androidx.ui.test.manifest)

    }


