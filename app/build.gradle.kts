plugins {
    alias(libs.plugins.android.application)
}


/*
 * Release signing. The keystore and its passwords live outside the repository, in
 * ~/.wl-keys/windowslauncher-release.credentials.txt (keystore, alias, storepass, keypass). If that
 * file is missing, release builds stay unsigned rather than failing.
 */
val releaseCreds: Map<String, String>? =
    file(System.getProperty("user.home") + "/.wl-keys/windowslauncher-release.credentials.txt")
        .takeIf { it.exists() }
        ?.readLines()
        ?.filter { it.contains(":") }
        ?.associate { it.substringBefore(":").trim() to it.substringAfter(":").trim() }

android {
    namespace = "rocks.gorjan.gokixp"
    compileSdk = 36

    defaultConfig {
        applicationId = "rocks.gorjan.gokixp"
        minSdk = 29
        targetSdk = 36
        versionCode = 30
        versionName = "2.1.7"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    // Kotlin jvmTarget follows compileOptions.targetCompatibility (AGP built-in Kotlin)
    buildFeatures {
        viewBinding = true
    }

    /*
     * Two editions of one app, same package, so one can replace the other on the phone:
     *   launcher - the launcher alone.
     *   combined - the launcher with the WinBoard keyboard built in.
     */
    flavorDimensions += "edition"
    productFlavors {
        create("launcher") {
            dimension = "edition"
        }
        create("combined") {
            dimension = "edition"
            // Vosk's native library ships for every ABI; keep the two every phone uses.
            ndk {
                abiFilters += listOf("arm64-v8a", "armeabi-v7a")
            }
        }
    }
    testOptions {
        unitTests {
            // The Briefcase's wire code logs; a unit test should not have to care.
            isReturnDefaultValues = true
        }
    }
}

dependencies {

    add("combinedImplementation", project(":winboard-lib"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("pl.droidsonroids.gif:android-gif-drawable:1.2.29")

    // WindowManager for foldable device detection
    implementation("androidx.window:window:1.3.0")

    // OSMDroid for OpenStreetMap

    // PDF rendering with PdfBox
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")

    // Google Drive API
    implementation("com.google.android.gms:play-services-auth:21.0.0")
    implementation("com.google.apis:google-api-services-drive:v3-rev20240123-2.0.0") {
        exclude(group = "org.apache.httpcomponents")
        exclude(group = "org.apache.httpcomponents", module = "httpclient")
    }
    implementation("com.google.api-client:google-api-client-android:2.2.0") {
        exclude(group = "org.apache.httpcomponents")
    }
    implementation("com.google.http-client:google-http-client-gson:1.43.3") {
        exclude(group = "org.apache.httpcomponents")
    }
    implementation("com.google.http-client:google-http-client-android:1.43.3") {
        exclude(group = "org.apache.httpcomponents")
    }

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}