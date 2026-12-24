import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.compose) apply false
    alias(libs.plugins.byterails) apply false
    alias(libs.plugins.detekt)
    alias(libs.plugins.kover)
}

kotlin { jvmToolchain(21) }

// What every module is held to, in one place: a module's own build file adds only what it is made of.
allprojects {
    apply(plugin = "dev.detekt")
    apply(plugin = "org.jetbrains.kotlinx.kover")

    tasks.withType<KotlinCompilationTask<*>>().configureEach { compilerOptions.allWarningsAsErrors = true }
    tasks.withType<Test>().configureEach { useJUnitPlatform() }

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = true
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        source.setFrom("src")
    }
    dependencies {
        "detektPlugins"(rootProject.libs.detekt.ktlint)
        "detektPlugins"(rootProject.libs.flock.detekt.kotlin.idiom)
    }
    // detekt refuses a Kotlin compiler other than the one it was built with.
    configurations.named("detekt") {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.jetbrains.kotlin") useVersion(rootProject.libs.versions.detekt.engine.kotlin.get())
        }
    }
    // `detekt` knows no types, so rules such as UnsafeCallOnNullableType run only in the tasks per source set.
    tasks.matching { it.name == "check" }.configureEach { dependsOn(tasks.withType<Detekt>()) }

    dependencyLocking { lockAllConfigurations() }

    // byterails reads the classes and sources of a source set called `main`, which a multiplatform module
    // does not have. This gives it one that holds what the JVM target compiles; nothing is compiled twice.
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        val kotlin = extensions.getByType<KotlinMultiplatformExtension>()
        extensions.getByType<SourceSetContainer>().create("main") {
            java.setSrcDirs(listOf("src/commonMain/kotlin", "src/jvmMain/kotlin"))
            (output.classesDirs as ConfigurableFileCollection).setFrom(
                provider { kotlin.targets.getByName("jvm").compilations.getByName("main").output.classesDirs },
            )
        }
    }
}

// No dependency on a module's code: these tests know the server only as a process that speaks HTTP.
val acceptanceTest: SourceSet by sourceSets.creating
val serverApp: Configuration by configurations.creating {
    isCanBeConsumed = false
    attributes { attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME)) }
}

dependencies {
    "acceptanceTestImplementation"(kotlin("test-junit5"))
    "acceptanceTestImplementation"(libs.kotlinx.serialization.json)
    serverApp(project(":server"))

    // One coverage report for the whole product, where the factory looks for it.
    kover(project(":domain"))
    kover(project(":contract"))
    kover(project(":server"))
    kover(project(":app"))
}

val acceptanceTestTask = tasks.register<Test>("acceptanceTest") {
    description = "Starts the server as its own process and checks what a caller gets."
    group = "verification"
    testClassesDirs = acceptanceTest.output.classesDirs
    classpath = acceptanceTest.runtimeClasspath
    val server: FileCollection = serverApp
    inputs.files(server).withNormalizer(ClasspathNormalizer::class)
    doFirst {
        systemProperty("server.classpath", server.asPath)
        systemProperty("server.mainClass", "com.example.app.server.MainKt")
    }
}

// No threshold on purpose: over a whole code base it lets new code hide behind old; the factory looks at
// the lines of each change.
kover { currentProject { sources { excludedSourceSets.add(acceptanceTest.name) } } }

tasks.check { dependsOn(acceptanceTestTask, "koverXmlReport") }
