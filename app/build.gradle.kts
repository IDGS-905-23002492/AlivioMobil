plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.aliviomobile"

    // Cambiado a la API 37 para cumplir con los requerimientos de AndroidX Core 1.19.0
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.aliviomobile"
        minSdk = 26
        targetSdk = 37 // Sube también el target a la 37 para que vaya en sincronía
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("org.osmdroid:osmdroid-android:6.1.18")
    implementation("com.google.zxing:core:3.5.3") // Librería de procesamiento del QR
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}