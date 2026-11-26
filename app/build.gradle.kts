
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.videosaver"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.videosaver"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    // Java 버전을 17로 통일
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Kotlin 버전을 17로 통일
    kotlinOptions {
        jvmTarget = "17"
    }
}

}
