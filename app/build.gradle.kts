plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("kotlin-kapt")
    id("com.google.dagger.hilt.android") version "2.57"
    id ("kotlin-parcelize")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.equinoterapia.app"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.equinoterapia.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }


    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        viewBinding = true
    }

    kotlin {
        jvmToolchain(17)
    }
}

dependencies {

    //NavComponent
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    //DaggerHilt
    implementation("com.google.dagger:hilt-android:2.57")
    implementation(libs.navigation.fragment.ktx)
    implementation(libs.navigation.ui.ktx)
    kapt("com.google.dagger:hilt-compiler:2.57")

    // Retrofit y Gson
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.3.9")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")

    // Para el Escáner QR
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // Librería para el One Tap Sign-In
    implementation("com.google.android.gms:play-services-auth:21.1.0")

    // Para la Ubicación (Google Play Services)
    implementation("com.google.android.gms:play-services-location:21.3.0")
    // recarga de listado
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")


    // La forma correcta es con "com.github" si usas jitpack o "com.bumptech.glide" para MavenCentral
    implementation("com.github.bumptech.glide:glide:4.16.0")
    // Si usas Kotlin, es mejor usar ksp o kapt en lugar de annotationProcessor
    kapt("com.github.bumptech.glide:compiler:4.16.0")

    //room
    val room_version = "2.8.4"

    implementation("androidx.room:room-runtime:$room_version")
    implementation("androidx.room:room-ktx:${room_version}")

    ksp("androidx.room:room-compiler:$room_version")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
