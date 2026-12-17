package dev.foldkit.buildlogic

import com.android.build.gradle.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

class FoldKitAndroidLibraryPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")
            pluginManager.apply("org.jetbrains.kotlin.android")
            pluginManager.apply("foldkit.publishing")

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

                android.publishing {
                    singleVariant("release") {
                        withSourcesJar()
                    }
                }
            }

            tasks.withType(KotlinCompile::class.java).configureEach { task ->
                task.kotlinOptions.jvmTarget = "11"
            }

            afterEvaluate {
                extensions.configure(PublishingExtension::class.java) { publishing ->
                    if (publishing.publications.findByName("release") == null) {
                        publishing.publications.create("release", MavenPublication::class.java) { pub ->
                            pub.from(components.getByName("release"))
                        }
                    }
                }
            }
        }
    }
}
