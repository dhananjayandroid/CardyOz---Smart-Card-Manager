plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

val localProperties = rootProject.file("local.properties").let { file ->
    if (file.exists()) {
        file.readLines().mapNotNull { line ->
             val trimmed = line.trim()
             if (trimmed.isEmpty() || trimmed.startsWith("#")) return@mapNotNull null
             val parts = trimmed.split("=", limit = 2)
             if (parts.size >= 2) parts[0].trim() to parts[1].trim() else null
        }.toMap()
    } else {
        emptyMap()
    }
}

val admobAppId = localProperties["ADMOB_APP_ID"].orEmpty()

android {
    namespace = "com.apprerum.creditcardtracker"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.djay.cardyoz"
        minSdk = 26
        targetSdk = 36
        versionCode = 4
        versionName = "4.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        


        val admobBannerIdProd = localProperties["ADMOB_BANNER_ID_PROD"] ?: ""
        val admobBannerIdTest = localProperties["ADMOB_BANNER_ID_TEST"].orEmpty()
            .ifBlank { "ca-app-pub-3940256099942544/6300978111" }

        manifestPlaceholders["ADMOB_APP_ID"] = admobAppId
        buildConfigField("String", "ADMOB_BANNER_ID_PROD", "\"$admobBannerIdProd\"")
        buildConfigField("String", "ADMOB_BANNER_ID_TEST", "\"$admobBannerIdTest\"")
    }

    buildTypes {
        debug {
            manifestPlaceholders["ADMOB_APP_ID"] = admobAppId.ifBlank {
                "ca-app-pub-3940256099942544~3347511713"
            }
        }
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
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    
    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    // WorkManager
    implementation(libs.work.runtime.ktx)

    // Accompanist (Permissions)
    implementation(libs.accompanist.permissions)

    // AdMob
    implementation(libs.play.services.ads)
    implementation(libs.lottie.compose)

    testImplementation(libs.junit)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.mockito.inline)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
