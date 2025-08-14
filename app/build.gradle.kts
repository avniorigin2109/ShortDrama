plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.hilt.android)
}

android {
    namespace = "drama.shortseries.novelshort.moviesapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "drama.shortseries.novelshort.moviesapp"
        minSdk = 21
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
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

    buildFeatures {
        dataBinding = true
        viewBinding = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}
apply(from = "https://ve-vos.volccdn.com/script/vevos-repo-base.gradle")

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    implementation(files("libs/v1.6.0.0_pssdk.aar"))
    implementation(libs.okhttp)
    implementation(libs.androidx.viewpager2)
    implementation(libs.glide)
    implementation(libs.play.services.ads.identifier)
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk7:1.3.61")
// video player
    implementation("com.bytedanceapi:ttsdk-player_standard:1.47.200.2")
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation("com.tbuonomo:dotsindicator:5.1.0")
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)

    // BytePlus VOD SDK dependencies
//    implementation ("com.bytedanceapi:ttsdk-player_premium:1.43.300.3")
//    implementation ("com.bytedance.applog:RangersAppLog-Lite-global:6.14.3")

}