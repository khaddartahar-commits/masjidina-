plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.masjidina.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.masjidina.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")

    // تخزين الإعدادات والإحداثيات محلياً
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // حساب مواقيت الصلاة فلكياً بدون إنترنت (من GitHub / Maven Central)
    implementation("com.batoulapps.adhan:adhan2:0.0.5")

    // Coroutines للمزامنة الاختيارية بالإنترنت وGPS
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
