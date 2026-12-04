plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.tlcreativestudio.mogkeyboard"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.tlcreativestudio.mogkeyboard"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0-experimental"
    }
}
