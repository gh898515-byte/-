plugins {
    // 기존 플러그인 설정 유지
}

android {
    // 기존 namespace, compileSdk 등 설정 유지

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    // 기존 defaultConfig, buildTypes 등은 그대로 유지
}
