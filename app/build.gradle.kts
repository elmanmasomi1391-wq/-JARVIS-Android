plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.elman.jarvis"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.elman.jarvis"
        minSdk = 26
        targetSdk = 32
        versionCode = 3
        versionName = "2.1"
    }
}
