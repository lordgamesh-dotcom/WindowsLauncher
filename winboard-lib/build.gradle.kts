/*
 * WinBoard as a library, so the launcher can ship with the keyboard inside its own APK.
 *
 * The source is not copied: it is the same tree as winboard/app/src/main, which the
 * standalone WinBoard app builds from as well. The manifest is this module's own, with only
 * the components and permissions the keyboard needs, because an application's name, icon,
 * theme and backup rules belong to whichever APK the library is merged into.
 */
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "rocks.gorjan.winboard"
    compileSdk = 36

    defaultConfig {
        minSdk = 29
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    sourceSets {
        getByName("main") {
            manifest.srcFile("src/main/AndroidManifest.xml")
            java.srcDirs("../winboard/app/src/main/java")
            kotlin.srcDirs("../winboard/app/src/main/java")
            res.srcDirs("../winboard/app/src/main/res")
            assets.srcDirs("../winboard/app/src/main/assets")
        }
    }

    lint {
        fatal += "NewApi"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation("pl.droidsonroids.gif:android-gif-drawable:1.2.29")
    implementation("com.alphacephei:vosk-android:0.3.75@aar")
    implementation("net.java.dev.jna:jna:5.18.1@aar")
}
