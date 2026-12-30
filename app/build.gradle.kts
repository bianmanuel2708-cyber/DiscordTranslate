plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.discordtranslate"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.discordtranslate"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "1.0"
    }
}
dependencies {
    implementation("com.google.mlkit:translate:17.0.3")
}
