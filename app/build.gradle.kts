plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers"
        minSdk = 29
        targetSdk = 36
        versionCode = 7
        versionName = "7.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // TODO(base-url): replace placeholder with the real STAGING base URL. Must end with "/".
            buildConfigField("String", "BASE_URL", "\"https://admin.fefdygo.com/teacher/v1/\"")
            // TODO(image-url): confirm the real STAGING image prefix. Prepended to profileimage. Must end with "/".
            buildConfigField("String", "IMAGE_BASE_URL", "\"https://file.fefdygo.com/\"")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // TODO(base-url): replace placeholder with the real LIVE base URL. Must end with "/".
            buildConfigField("String", "BASE_URL", "\"https://admin.fefdygo.com/teacher/v1/\"")
            // TODO(image-url): replace with the real LIVE image prefix. Must end with "/".
            buildConfigField("String", "IMAGE_BASE_URL", "\"https://file.fefdygo.com/\"")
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
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.swiperefreshlayout)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    // Firebase Cloud Messaging (for fcmtoken)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    // Lifecycle / Fragment
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.fragment.ktx)

    // Image loading
    implementation(libs.coil)

    // Retrofit / OkHttp / Gson
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)

    // DataStore
    implementation(libs.androidx.datastore.preferences)

    // Logging
    implementation(libs.timber)

    // In-app updates (immediate only — see core/update/InAppUpdateManager.kt)
    implementation(libs.play.app.update)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
