import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)

    id("app.cash.sqldelight") version "2.1.0"
    kotlin("plugin.serialization") version "2.0.0"
    id("com.google.gms.google-services")
    alias(libs.plugins.crashlytics) apply false
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }
    
    jvm("desktop")


    sourceSets {
        val desktopMain by getting
        val commonMain by getting {
            kotlin.srcDir("build/generated/sharedConfig")
        }
        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)

            //            ktor engine
            implementation(libs.ktor.client.okhttp)
//            DB
            implementation(libs.android.driver)
            // Import the BoM for the Firebase platform
            implementation(platform("com.google.firebase:firebase-bom:33.16.0"))

            // Add the dependency for the Firebase Authentication library
            // When using the BoM, you don't specify versions in Firebase library dependencies
            implementation(libs.firebase.auth)

            // Also add the dependencies for the Credential Manager libraries and specify their versions
            implementation(libs.androidx.credentials)
            implementation(libs.androidx.credentials.play.services.auth)
            implementation(libs.googleid)

            implementation(libs.androidx.camera.core)
            implementation(libs.androidx.camera.camera2)
            implementation(libs.androidx.camera.lifecycle)
            implementation(libs.androidx.camera.view)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.kotlinx.datetime)
            //            Networking
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.client.encoding)
            implementation(libs.ktor.client.auth)
//            DB
            implementation(libs.sqdelight.coroutine)
//            koin
            implementation(libs.insert.koin.koin.compose)
            implementation(libs.insert.koin.koin.compose.viewmodel)
            implementation(libs.koin.compose.viewmodel.navigation)
//            adaptive layout
            implementation(libs.adaptive)
            //          adaptive layout for tablet
            implementation(libs.androidx.material3.adaptive.navigation.suite)
            //            kotlinx io
            implementation(libs.kotlinx.io.core)
            // logging
            implementation(libs.napier)
            //            3rd party
            implementation(libs.cmptoast)
//          chart
            implementation(libs.vico.multiplatform)

            implementation(libs.androidx.material.icons.extended)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.okhttp.v330)

            implementation(libs.kmqtt.common)
            implementation(libs.kmqtt.client)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }

        iosMain.dependencies {
            //            ktor engine
            implementation(libs.ktor.client.darwin)
            implementation(libs.native.driver)
        }
        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)

            implementation(libs.ktor.client.cio)
            implementation(libs.ktor.server.core)
            implementation(libs.ktor.server.cio)
//            DB
            implementation(libs.sqlite.driver)
        }
    }
}

android {
    namespace = "com.codingwitharul.bill_it"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.codingwitharul.bill_it"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
        }
        getByName("release") {
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = false
        }
    }

    signingConfigs {
        getByName("debug") {
            keyAlias = "bookmyslot"
            keyPassword = "123456"
            storeFile = rootProject.file("android.jks")
            storePassword = "123456"
        }
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}

sqldelight {
    databases {
        create("BillItDb") {
            packageName.set("com.codingwitharul.bill_it.db")
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.codingwitharul.bill_it.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.codingwitharul.bill_it"
            packageVersion = "1.0.0"
        }
    }
}

// Task for generate config file for all platform
val generateSharedConfig by tasks.registering {
    val configFile = rootProject.file("config.json")
    val outputDir = File("${project.buildDir}/generated/sharedConfig")
    outputs.dir(outputDir)

    doLast {
        outputDir.mkdirs()
        val gson = Gson()
        val type = object : TypeToken<Map<String, Any>>() {}.type
        val configMap: Map<String, Any> = gson.fromJson(configFile.readText(), type)

        val constants = buildString {
            for ((key, value) in configMap) {
                val safeKey = key.uppercase().replace(Regex("[^A-Z0-9_]"), "_")
                val constVal = when (value) {
                    is Boolean -> "const val $safeKey = $value"
                    is Number -> "const val $safeKey = $value"
                    else -> "const val $safeKey = \"${value}\""
                }
                appendLine("    $constVal")
            }
        }

        File(outputDir, "Config.kt").writeText(
            """
        package com.config.shared

        object Config {
            $constants
        }
        """.trimIndent()
        )
    }
}

tasks.named("compileKotlinMetadata") {
    dependsOn("generateSharedConfig")
}