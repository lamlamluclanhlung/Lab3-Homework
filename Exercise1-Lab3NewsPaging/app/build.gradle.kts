plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.lab3newspaging"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.lab3newspaging"
        minSdk = 24
        targetSdk = 36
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        mlModelBinding = true
    }
}

dependencies {
// Core Android
    implementation("androidx.core:core-ktx:1.13.1")

// AppCompat để dùng AppCompatActivity
    implementation("androidx.appcompat:appcompat:1.7.0")

// Activity KTX để dùng by viewModels()
    implementation("androidx.activity:activity-ktx:1.9.3")

// Lifecycle + ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")

// RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")

// Paging 3
    implementation("androidx.paging:paging-runtime-ktx:3.3.6")

// Retrofit + Gson
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

// Coil load image
    implementation("io.coil-kt:coil:2.7.0")

// Coroutine Android
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

// TensorFlow Lite Task Text
    implementation("org.tensorflow:tensorflow-lite-task-text:0.4.4")

    implementation("com.google.android.material:material:1.12.0")
}