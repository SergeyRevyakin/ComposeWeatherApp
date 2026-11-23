import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.BuiltArtifactsLoader

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.firebase)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.compose)
}

android {
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = "ru.serg.composeweatherapp"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 99
        versionName = "0.99"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    androidResources {
        generateLocaleConfig = true
    }

    // The app has an in-app language picker, so every language must ship in the base APK.
    bundle {
        language {
            enableSplit = false
        }
    }

    sourceSets {
        getByName("androidTest").assets.directories.add("$projectDir/schemas")
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
    }

    flavorDimensions += "environment"
//    productFlavors {
//        create("prod") {
//            dimension = "environment"
//            configure<CrashlyticsExtension> {
//                mappingFileUploadEnabled = true
//            }
//        }
//    }
//    packaging {
//        resources {
//            excludes.add("META-INF/**")
//            excludes.add("META-INF/versions/**")
//        }
//    }

    namespace = "ru.serg.composeweatherapp"

//    testOptions {
//        unitTests {
//            isIncludeAndroidResources = true
//            isReturnDefaultValues = true
//
//            all {
//                it.useJUnitPlatform()
//                it.testLogging {
//                    events = setOf(TestLogEvent.FAILED, TestLogEvent.PASSED, TestLogEvent.SKIPPED)
//                    showCauses = true
//                    showExceptions = true
//                }
//            }
//        }
//    }

//    androidComponents {
//        onVariants(selector().withBuildType("release")) {
//            // Exclude AndroidX version files
//            it.packaging.resources.excludes.add("META-INF/*.version")
//        }
//    }

//    testOptions {
//        unitTests {
//
//            testLogging {
//
////                outputs.upToDateWhen {false}
//                events = setOf(TestLogEvent.FAILED, TestLogEvent.PASSED, TestLogEvent.SKIPPED)
//                showCauses = true
//                showExceptions = true
//            }
//        }
//    }
}

dependencies {
    implementation(project(":core:database"))
    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation(project(":core:network_visual_crossing_api"))
    implementation(project(":core:network_self_proxy"))
    implementation(project(":core:datastore"))
    implementation(project(":core:common"))
    implementation(project(":core:location"))
    implementation(project(":core:local"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:weather"))
    implementation(project(":core:navigation"))
    implementation(project(":core:mvi_core"))
    implementation(project(":feature:settings_feature"))
    implementation(project(":feature:language_selection"))
    implementation(project(":feature:choose_city_feature"))
    implementation(project(":feature:city_weather"))
    implementation(project(":feature:main_pager"))
    implementation(project(":service"))
    implementation(project(":work"))
    implementation(project(":widgets"))
    implementation(project(":feature:widget_settings_feature"))


    implementation(platform(libs.compose.bom))
    implementation(libs.bundles.compose)

    implementation(libs.bundles.permission.flow)

    implementation(libs.bundles.hilt)
    ksp(libs.bundles.hilt.ksp)

    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity.compose)

    implementation(libs.androidx.work.runtime.ktx)

    implementation(libs.androidx.datastore.preferences)

    implementation(libs.androidx.glance)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.kotlinx.serialization.json)
}
// Copies each built APK to build/outputs/renamed_apks/<variant>/serg_weather_<versionCode>_<variant>.apk
abstract class CopyRenamedApk : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val input: DirectoryProperty

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @get:Internal
    abstract val builtArtifactsLoader: Property<BuiltArtifactsLoader>

    @TaskAction
    fun taskAction() {
        val outputDir = output.get().asFile
        outputDir.deleteRecursively()
        outputDir.mkdirs()

        val builtArtifacts = builtArtifactsLoader.get().load(input.get())
            ?: throw GradleException("Cannot load APKs")

        builtArtifacts.elements.forEach { artifact ->
            val name = "serg_weather_${artifact.versionCode}_${builtArtifacts.variantName}.apk"
            File(artifact.outputFile).copyTo(File(outputDir, name), overwrite = true)
        }
    }
}

androidComponents {
    onVariants { variant ->
        val copyTask = tasks.register<CopyRenamedApk>(
            "copyRenamedApkFor${variant.name.replaceFirstChar { it.uppercase() }}"
        ) {
            output.set(layout.buildDirectory.dir("outputs/renamed_apks/${variant.name}"))
            builtArtifactsLoader.set(variant.artifacts.getBuiltArtifactsLoader())
        }
        variant.artifacts.use(copyTask).wiredWith { it.input }.toListenTo(SingleArtifact.APK)
    }
}
