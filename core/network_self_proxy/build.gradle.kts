plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.secrets)
}
android {
    namespace = "com.serg.network_self_proxy"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":core:datastore"))
    implementation(project(":core:common"))
    implementation(project(":core:model"))

    implementation(libs.bundles.ktor)
    implementation(libs.kotlinx.serialization.json)


    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)

    testImplementation(libs.ktor.test)
    testImplementation(project(":core:testing"))
}