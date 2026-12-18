plugins {
    alias(libs.plugins.android.application)
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.ayse.mulakatprova"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.ayse.mulakatprova"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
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

    // Ekranlar arası geçiş için Fragment
    implementation("androidx.fragment:fragment:1.8.6")

    // Room: soruları, kart durumlarını ve prova sonuçlarını saklar
    implementation("androidx.room:room-runtime:2.8.4")
    ksp("androidx.room:room-compiler:2.8.4")
    implementation("androidx.room:room-ktx:2.8.4")

    // Activity ve Fragment içinde lifecycleScope kullanımı
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")

    // CameraX: provada ön kamera görüntüsü ve kare analizi
    implementation("androidx.camera:camera-core:1.4.2")
    implementation("androidx.camera:camera-camera2:1.4.2")
    implementation("androidx.camera:camera-lifecycle:1.4.2")
    implementation("androidx.camera:camera-view:1.4.2")

    // ML Kit yüz algılama: model uygulamanın içindedir, internet gerekmez
    implementation("com.google.mlkit:face-detection:16.1.7")
}
