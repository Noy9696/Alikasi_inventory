plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.inventory"
    compileSdk = 34 // stabil & udah resmi, ganti 36 kalau SDK kamu udah update

    defaultConfig {
        applicationId = "com.example.inventory"
        minSdk = 21   // supaya support Android 5.0 ke atas (lebih banyak HP bisa install)
        targetSdk = 34
        versionCode = 1
        versionName =
            "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Tambahkan ini biar APK bisa jalan di semua arsitektur CPU
        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
  

    // Tambahin packaging biar gak error META-INF waktu build
    packaging {
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE",
                "META-INF/LICENSE.txt",
                "META-INF/license.txt",
                "META-INF/NOTICE",
                "META-INF/NOTICE.txt",
                "META-INF/notice.txt",
                "META-INF/ASL2.0"
            )
        }
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // UI
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.drawerlayout:drawerlayout:1.2.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // Lifecycle
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata:2.7.0")

    // Network
    implementation("com.android.volley:volley:1.2.1")

    // HTTP Server & SSH
    implementation("org.nanohttpd:nanohttpd:2.3.1")
    implementation("com.jcraft:jsch:0.1.55")

    // Swipe refresh (STABLE)
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
}

