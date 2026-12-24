plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose)
    alias(libs.plugins.byterails)
}

kotlin {
    jvmToolchain(21)
    // Named `jvm`, not `desktop`: the factory's gate finds a JVM target by its task names.
    jvm()
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":domain"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
        }
        jvmMain.dependencies {
            // Every desktop a person may run it on, so that the locked versions are the same on each.
            implementation(compose.desktop.linux_x64)
            implementation(compose.desktop.linux_arm64)
            implementation(compose.desktop.macos_x64)
            implementation(compose.desktop.macos_arm64)
            implementation(compose.desktop.windows_x64)
        }
        // Screens are tested on the JVM only: there a test needs no browser.
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.compose.ui.test)
        }
    }
}

compose.desktop { application { mainClass = "com.example.app.app.MainKt" } }

// The web app has no tests of its own yet, so nothing else would compile it.
tasks.check { dependsOn("wasmJsMainClasses") }

byterails { rulesFile = file("byterails.dsl") }
