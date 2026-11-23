plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "ru.serg.mvi_core"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }
}

dependencies {
    implementation(libs.androidx.navigation3.lifecycle.viewmodel)
}