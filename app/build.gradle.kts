plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.mywatchlist"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.mywatchlist"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

// SOLUSI UNTUK DUPLIKASI KELAS R: Paksa semua dependensi menggunakan versi yang sama
configurations.all {
    resolutionStrategy {
        force(libs.annotation.experimental)
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Retrofit
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)
    implementation(libs.gson)

    // Glide
    implementation(libs.glide)
    annotationProcessor(libs.glide.compiler)

    // Navigation (Downgraded to stable 2.8.5 and excluded experimental to be safe)
    implementation(libs.navigation.fragment) {
        exclude(group = "androidx.annotation", module = "annotation-experimental")
    }
    implementation(libs.navigation.ui) {
        exclude(group = "androidx.annotation", module = "annotation-experimental")
    }

    implementation(libs.recyclerview)
    implementation(libs.swiperefreshlayout)
    implementation(libs.fragment)
    
    // Explicitly add it here
    implementation(libs.annotation.experimental)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}