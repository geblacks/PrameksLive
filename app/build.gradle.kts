plugins {
    id("com.android.application")
}

android {
    namespace = "com.geblacks.prameks"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.geblacks.prameks"
        minSdk = 26
        targetSdk = 34
        versionCode = 2
        versionName = "1.1"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(platform("org.jetbrains.kotlin:kotlin-bom:1.9.24"))
    implementation("androidx.webkit:webkit:1.11.0")
}
