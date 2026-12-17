plugins {
    `java-gradle-plugin`
    kotlin("jvm") version "1.9.22"
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(libs.android.gradlePlugin)
    implementation(libs.kotlin.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("foldkitPublishing") {
            id = "foldkit.publishing"
            implementationClass = "dev.foldkit.buildlogic.FoldKitPublishingPlugin"
        }
        register("foldkitKmpLibrary") {
            id = "foldkit.kmp.library"
            implementationClass = "dev.foldkit.buildlogic.FoldKitKmpLibraryPlugin"
        }
        register("foldkitAndroidLibrary") {
            id = "foldkit.android.library"
            implementationClass = "dev.foldkit.buildlogic.FoldKitAndroidLibraryPlugin"
        }
    }
}
