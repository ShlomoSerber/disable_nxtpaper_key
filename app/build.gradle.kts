plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.nxtpaperkeyoff"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.nxtpaperkeyoff"
        minSdk = 30
        targetSdk = 35
        versionCode = 2
        versionName = "1.1"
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
}
