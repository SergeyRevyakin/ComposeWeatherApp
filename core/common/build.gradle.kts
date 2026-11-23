plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "ru.serg.common"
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
    implementation(project(":res:strings"))
    implementation(project(":res:drawables"))

    implementation(libs.kotlinx.coroutines.android)

    testImplementation(project(":core:testing"))
}