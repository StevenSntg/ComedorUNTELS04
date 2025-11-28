plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.services)
    id("com.google.devtools.ksp") version "2.0.21-1.0.28"
}

android {
    namespace = "pe.edu.untels.comedoruntels04"
    compileSdk = 36
    defaultConfig {
        applicationId = "pe.edu.untels.comedoruntels04"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    // Navigation Component
    implementation("androidx.navigation:navigation-fragment-ktx:2.8.5")
    implementation("androidx.navigation:navigation-ui-ktx:2.8.5")
    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    // CardView
    implementation("androidx.cardview:cardview:1.0.0")
    // ViewPager2 (para tabs en menú)
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    // Material Design
    implementation("com.google.android.material:material:1.12.0")
    // Room Database
    val room_version = "2.6.1"
    implementation("androidx.room:room-runtime:$room_version")
    implementation("androidx.room:room-ktx:$room_version")
    ksp("androidx.room:room-compiler:$room_version")
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    // Lifecycle components
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.7")
    // WorkManager para tareas en segundo plano
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    // Google Play Services Location para GPS
    implementation("com.google.android.gms:play-services-location:21.3.0")
    // Google Maps
    implementation("com.google.android.gms:play-services-maps:19.0.0")

    // Firebase BoM (Bill of Materials) - Gestiona versiones automáticamente
    implementation(platform(libs.firebase.bom))

    // Firebase Authentication
    implementation(libs.firebase.auth.ktx)

    // Firebase Realtime Database (Para sincronización en tiempo real)
    implementation(libs.firebase.database.ktx)

    // Firebase Firestore
    implementation(libs.firebase.firestore.ktx)

    // Firebase Analytics
    implementation(libs.firebase.analytics.ktx)

    // Firebase Cloud Messaging (Notificaciones push)
    implementation(libs.firebase.messaging.ktx)

    // Firebase Storage (Para subir imágenes de perfil, menús, etc.)
    implementation(libs.firebase.storage.ktx)

    // Google Sign-In para Firebase Auth
    implementation(libs.play.services.auth)

    // Credentials Manager para autenticación moderna
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)

    // Glide para cargar imágenes de manera eficiente
    implementation(libs.glide)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}