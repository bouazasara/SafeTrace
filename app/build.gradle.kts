plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("androidx.navigation.safeargs.kotlin")
}

android {
    namespace = "com.safetrace.safetraceapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.safetrace.safetraceapp"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        // Universal ABI support for all devices (4KB, 16KB, 64KB page sizes)
        ndk {
            abiFilters.addAll(listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64"))
            // Enable 16KB alignment for native libraries
            ndkVersion = "29.0.14206865"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            isDebuggable = false
        }
        debug {
            isDebuggable = true
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    buildFeatures {
        viewBinding = true
    }

    // Comprehensive packaging for universal compatibility
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "META-INF/proguard/androidx-*.pro"
        }
        dex {
            useLegacyPackaging = false
        }
        jniLibs {
            // Use new packaging with 16KB alignment support
            useLegacyPackaging = false
            // Exclude problematic native libraries with incorrect alignment
            excludes.add("lib/arm64-v8a/libimage_processing_util_jni.so")
            excludes.add("lib/x86_64/libimage_processing_util_jni.so")
            excludes.add("lib/armeabi-v7a/libimage_processing_util_jni.so")
            excludes.add("lib/x86/libimage_processing_util_jni.so")
        }
    }

    // Android resources optimization
    androidResources {
        noCompress += listOf("webm", "m4a", "m4v", "mov", "mpeg4", "mpg4", "ogg", "pdf", "wav")
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
    ndkVersion = "29.0.14206865"
}

dependencies {

    // Core
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("com.google.android.material:material:1.13.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")

    // Navigation Component
    implementation("androidx.navigation:navigation-fragment-ktx:2.9.6")
    implementation("androidx.navigation:navigation-ui-ktx:2.9.6")

    // Lifecycle components (ViewModel and LiveData)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-common-java8:2.10.0")

    // Room components
    val room_version = "2.6.1"
    //noinspection GradleDependency
    implementation("androidx.room:room-runtime:$room_version")
    ksp("androidx.room:room-compiler:$room_version")
    implementation("androidx.room:room-ktx:$room_version")

    // CameraX
    val camerax_version = "1.3.2"
    implementation("androidx.camera:camera-core:$camerax_version")
    implementation("androidx.camera:camera-camera2:$camerax_version")
    implementation("androidx.camera:camera-lifecycle:$camerax_version")
    implementation("androidx.camera:camera-video:$camerax_version")
    implementation("androidx.camera:camera-view:$camerax_version")
    implementation("androidx.camera:camera-extensions:$camerax_version")

    // Location Services (FusedLocationProvider)
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
}
