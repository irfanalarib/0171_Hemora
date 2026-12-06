plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // #tambahan plugin untuk @Serializable (ubah JSON <-> data class)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.example.hemora"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.hemora"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // #tambahan: kumpulan ikon (Add, Edit, ArrowBack, dll)
    implementation("androidx.compose.material:material-icons-extended:1.7.8")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // #tambahan
    implementation(libs.lifecycle.viewmodel.compose)   // viewModel() di Composable
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.navigation.compose)            // NavHost, composable(), navigate()
    implementation(libs.retrofit.serialization)        // Retrofit + konverter JSON
    implementation(libs.kotlinx.serialization.json)    // Json { ignoreUnknownKeys = true }
    implementation(libs.okhttp)                        // klien HTTP
    implementation(libs.okhttp.logging)                // log request/respons di Logcat
}