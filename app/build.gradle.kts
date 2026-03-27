plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
<<<<<<< HEAD
=======

>>>>>>> 619ddf3e7b14fe59ad09e4404bcde61d05673f09
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.myappsaleone"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.myappsaleone"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
<<<<<<< HEAD
=======
    implementation("androidx.recyclerview:recyclerview:1.3.2")
>>>>>>> 619ddf3e7b14fe59ad09e4404bcde61d05673f09
    implementation("androidx.core:core-ktx:1.10.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
<<<<<<< HEAD

    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")

    // ROOM
    implementation("androidx.room:room-runtime:2.5.2")
    ksp("androidx.room:room-compiler:2.5.2")
    implementation("androidx.room:room-ktx:2.5.2")

    // Gson
    implementation("com.google.code.gson:gson:2.10.1")
}
=======
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.6.2")
    // Activity – para usar enableEdgeToEdge
    implementation("androidx.activity:activity-ktx:1.8.0")

    // Room
    implementation("androidx.room:room-runtime:2.5.2")
    ksp("androidx.room:room-compiler:2.5.2")      // se estiver usando KSP
    // ou kapt("androidx.room:room-compiler:2.5.2") se preferir kapt
    implementation("androidx.room:room-ktx:2.5.2")
}
>>>>>>> 619ddf3e7b14fe59ad09e4404bcde61d05673f09
