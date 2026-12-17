package dev.foldkit.buildlogic

import com.android.build.gradle.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class FoldKitKmpLibraryPlugin : Plugin<Project> {
    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.multiplatform")
            pluginManager.apply("com.android.library")
            pluginManager.apply("foldkit.publishing")

            extensions.configure(KotlinMultiplatformExtension::class.java) { kmp ->
                kmp.applyDefaultHierarchyTemplate()

                kmp.androidTarget {
                    publishLibraryVariants("release")
                    compilations.all { compilation ->
                        compilation.kotlinOptions {
                            jvmTarget = "11"
                        }
                    }
                }

                kmp.jvm {
                    compilations.all { compilation ->
                        compilation.kotlinOptions {
                            jvmTarget = "11"
                        }
                    }
                }

                kmp.iosX64()
                kmp.iosArm64()
                kmp.iosSimulatorArm64()
            }

            extensions.configure(LibraryExtension::class.java) { android ->
                android.compileSdk = 33

                android.defaultConfig {
                    minSdk = 24
                    consumerProguardFiles("consumer-rules.pro")
                }

                android.compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_11
                    targetCompatibility = JavaVersion.VERSION_11
                }

                android.testOptions {
                    unitTests.isIncludeAndroidResources = true
                    unitTests.isReturnDefaultValues = true
                }
            }
        }
    }
}
