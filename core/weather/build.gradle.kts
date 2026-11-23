plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.serg.weather"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()

        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {

    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation(project(":core:network_visual_crossing_api"))
    implementation(project(":core:network_self_proxy"))
    implementation(project(":core:local"))
    implementation(project(":core:common"))
    implementation(project(":res:drawables"))

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.bundles.hilt)
    ksp(libs.bundles.hilt.ksp)

    testImplementation(libs.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
}