@file:Suppress("DEPRECATION")

import org.jetbrains.kotlin.fir.declarations.builder.buildScript


plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsKotlinAndroid)
    id("com.google.gms.google-services")
    id("com.google.devtools.ksp")


}

android {
    namespace = "com.example.musict"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.example.musict"
        minSdk = 24
        targetSdk = 34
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}
dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.androidx.media)
    implementation (libs.github.glide.v4160)
    annotationProcessor(libs.compiler.v4120)
    implementation (libs.google.exoplayer)
    implementation(libs.material.v140)
    implementation (libs.androidx.media.v160)
    implementation (libs.play.services.ads)
    implementation(libs.androidx.swiperefreshlayout)
    implementation(libs.glide.transformations)
    implementation(libs.okhttp)
    implementation(libs.okio)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation (libs.isoparser)
    implementation (libs.muxer)
    implementation(libs.commons.io)
    implementation(libs.converter.scalars)
    implementation (libs.converter.moshi)
    implementation (libs.circleimageview)
    implementation(libs.androidx.work.runtime.ktx)
    implementation ("androidx.room:room-runtime:2.5.0")
    implementation ("androidx.room:room-ktx:2.5.0")
    ksp ("androidx.room:room-compiler:2.5.0")



























}

