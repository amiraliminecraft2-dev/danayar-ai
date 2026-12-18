plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.danayar.offline"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.danayar.offline"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "0.1"
    }
}
