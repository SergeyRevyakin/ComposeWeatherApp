import com.android.build.api.dsl.CommonExtension
import org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.secrets) apply false
    alias(libs.plugins.firebase) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.compose) apply false
    alias(libs.plugins.parcelize) apply false
    alias(libs.plugins.room) apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.layout.buildDirectory)
}

subprojects {
    listOf("com.android.application", "com.android.library").forEach { pluginId ->
        plugins.withId(pluginId) {
            extensions.configure<CommonExtension> {
                compileOptions.apply {
                    sourceCompatibility = JavaVersion.toVersion(libs.versions.javaVersion.get())
                    targetCompatibility = JavaVersion.toVersion(libs.versions.javaVersion.get())
                }
            }
        }
    }
    tasks.withType<KotlinJvmCompile>().configureEach {
        compilerOptions {
            jvmTarget = JvmTarget.fromTarget(libs.versions.javaVersion.get())
            optIn.add("kotlin.RequiresOptIn")
            progressiveMode.set(true)
            jvmDefault.set(JvmDefaultMode.NO_COMPATIBILITY)
        }
    }
}
