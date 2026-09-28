plugins {
    id("com.android.application")
}

android {
    namespace = "dev.solodev.disable_nxtpaper_key"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.solodev.disable_nxtpaper_key"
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
