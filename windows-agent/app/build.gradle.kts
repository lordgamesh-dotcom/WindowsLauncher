plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "rocks.gorjan.agent"
    compileSdk = 36

    defaultConfig {
        applicationId = "rocks.gorjan.agent"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        viewBinding = false
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("pl.droidsonroids.gif:android-gif-drawable:1.2.29")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
