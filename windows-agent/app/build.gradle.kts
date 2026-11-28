plugins {
    alias(libs.plugins.android.application)
}


/*
 * Release signing with the same key as the launcher. The keystore and its credentials live
 * outside the repository, in ~/.wl-keys. Without that file, release builds stay unsigned.
 */
val releaseCreds: Map<String, String>? =
    file(System.getProperty("user.home") + "/.wl-keys/windowslauncher-release.credentials.txt")
        .takeIf { it.exists() }
        ?.readLines()
        ?.filter { it.contains(":") }
        ?.associate { it.substringBefore(":").trim() to it.substringAfter(":").trim() }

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

    signingConfigs {
        create("release") {
            releaseCreds?.let {
                storeFile = file(it.getValue("keystore"))
                storePassword = it.getValue("storepass")
                keyAlias = it.getValue("alias")
                keyPassword = it.getValue("keypass")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (releaseCreds != null) signingConfig = signingConfigs.getByName("release")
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
