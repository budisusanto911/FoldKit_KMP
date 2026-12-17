import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework

plugins {
    id("foldkit.kmp.library")
}

kotlin {
    val xcf = XCFramework("FoldKitCore")
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { target ->
        target.binaries.framework {
            baseName = "FoldKitCore"
            isStatic = true
            xcf.add(this)
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
        androidMain.dependencies {
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.androidx.window)
            implementation(libs.androidx.lifecycle.common)
        }
        androidUnitTest.dependencies {
            implementation(libs.junit)
            implementation(libs.robolectric)
            implementation(libs.androidx.test.core)
            implementation(libs.androidx.test.ext.junit)
            implementation(libs.androidx.window.testing)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.androidx.activity.ktx)
        }
    }
}

android {
    namespace = "dev.foldkit.core"
}
