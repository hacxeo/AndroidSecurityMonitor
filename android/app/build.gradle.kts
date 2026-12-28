plugins {
    id("com.android.application")
}

android {
    namespace = "com.androidsecuritymonitor.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.androidsecuritymonitor.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
