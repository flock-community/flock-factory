plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.byterails)
}

kotlin {
    jvmToolchain(21)
    jvm()
    wasmJs { nodejs() }

    sourceSets {
        commonMain.dependencies { api(libs.kotlinx.serialization.json) }
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}

byterails { rulesFile = file("byterails.dsl") }
