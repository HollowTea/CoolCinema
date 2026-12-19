import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.devtools.ksp")
    id("androidx.navigation.safeargs.kotlin") version "2.9.8"
    alias(libs.plugins.hilt)
    id("kotlin-parcelize")
}

val properties = Properties().apply {
    load(rootProject.file("local.properties").inputStream())
}
val kinopoiskApiKey: String = properties.getProperty("KINOPOISK_API_KEY", "")

android {
    namespace = "com.example.mycinemapetproject"
    compileSdk = 36


    defaultConfig {
        applicationId = "com.example.mycinemapetproject"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "KINOPOISK_API_KEY", "\"$kinopoiskApiKey\"")
    }

    buildTypes {
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    //корутины
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    //fragment +viemodel
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.livedata)
    implementation(libs.androidx.lifecycle.runtime)

    //retrofit
    implementation(libs.retrofit)
    implementation(libs.retrofit.moshi)
    implementation(libs.moshi)
    //implementation(libs.moshi.kotlin) - тащит kapt под собой, он мне не нужен, использую @JsonClass(generateAdapter = true)
    implementation(libs.okhttp3)
    ksp("com.squareup.moshi:moshi-kotlin-codegen:1.15.2")

    //glide
    implementation(libs.glide)

    //recyclerview
    implementation(libs.recyclerview)
    implementation(libs.paging)
    implementation(libs.swipe)

    //navigation
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)

    //room
    implementation(libs.room.ktx)
    implementation(libs.room.paging)
    implementation(libs.room.runtime)
    ksp(libs.room.compiler)

    //datastore для хранения состояний защищенно
    implementation(libs.datastore)

    //Hilt зависимость
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}