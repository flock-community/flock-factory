plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.byterails)
}

kotlin {
    jvmToolchain(21)
    jvm()
    wasmJs { nodejs() }

    sourceSets {
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}

byterails { rulesFile = file("byterails.dsl") }
